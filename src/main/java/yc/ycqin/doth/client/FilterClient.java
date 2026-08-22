package yc.ycqin.doth.client;

import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.shader.Shader;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.client.shader.ShaderUniform;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 客户端冷暖滤镜（仅客户端，纯视觉）。
 *
 * 直接复用 SRP 的星界后处理滤镜 shader：
 *   cold = srparasites:shaders/post/star_cold.json
 *   hot  = srparasites:shaders/post/star_warm.json
 * 机制照抄 SRP 原版 BreatheShaderManager / StarWorldShaderManager：
 *   - enable/disable 开关，首次开启时懒注册到事件总线，关闭后自动注销
 *   - onClientTick 里用 EntityRenderer.loadShader / stopUseShader 加载/停止
 *   - 每帧给 ShaderGroup 喂 SRP_Time / SRP_Exposure / SRP_Fade / SRP_HandLight
 *   - SRP_Fade 淡入淡出（淡入 0.035/tick、淡出 0.05/tick，与 SRP 一致）
 *
 * 按键循环 关闭 → 寒冷 → 炎热 → 关闭；命令 /dothfilter [cold|hot|off]。
 */
@SideOnly(Side.CLIENT)
public final class FilterClient {

    private static final Logger LOG = LogManager.getLogger("DOTH-Filter");

    // SRP 原版星界滤镜 shader
    private static final ResourceLocation SHADER_COLD = new ResourceLocation("srparasites", "shaders/post/star_cold.json");
    private static final ResourceLocation SHADER_HOT = new ResourceLocation("srparasites", "shaders/post/star_warm.json");

    public enum Mode {
        OFF("关闭"),
        COLD("寒冷"),
        HOT("炎热");

        private final String display;

        Mode(String display) {
            this.display = display;
        }

        public String getDisplay() {
            return display;
        }
    }

    private static final FilterClient INSTANCE = new FilterClient();

    public static FilterClient get() {
        return INSTANCE;
    }

    // ===================== 静态门面（按键/命令用） =====================

    public static Mode getMode() {
        return INSTANCE.mode;
    }

    public static String getModeName() {
        return INSTANCE.mode.getDisplay();
    }

    /** 按键循环切换 关闭 → 寒冷 → 炎热 → 关闭。 */
    public static Mode toggleMode() {
        INSTANCE.applyMode(Mode.values()[(INSTANCE.mode.ordinal() + 1) % Mode.values().length]);
        return INSTANCE.mode;
    }

    public static void setMode(Mode m) {
        INSTANCE.applyMode(m);
    }

    // ===================== 实例状态与逻辑（照抄 SRP ShaderManager） =====================

    private Mode mode = Mode.OFF;
    private boolean registered = false;
    private boolean applied = false;
    private int lastW = -1;
    private int lastH = -1;
    private long nextRetryMs = 0L;
    private long startNs = 0L;
    private float fade = 0.0F;
    private boolean fadingOut = false;
    private ResourceLocation activeShader = null;

    private static Field F_LIST_SHADERS;

    private FilterClient() {}

    public void applyMode(Mode m) {
        this.mode = m;
        if (m == Mode.OFF) {
            LOG.info("[DOTH Filter] disable()");
        } else {
            if (!this.registered) {
                MinecraftForge.EVENT_BUS.register(this);
                this.registered = true;
            }
            if (!this.applied || this.activeShader == null) {
                this.startNs = System.nanoTime();
            }
            LOG.info("[DOTH Filter] enable mode=" + m.getDisplay());
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null) return;

        EntityRenderer er = mc.entityRenderer;
        ShaderGroup current = er.getShaderGroup();

        ResourceLocation wanted = (this.mode == Mode.COLD) ? SHADER_COLD
                : (this.mode == Mode.HOT) ? SHADER_HOT : null;

        if (wanted == null) {
            // 关闭：淡出后停止（照抄 StarWorldShaderManager.fadeOutOrStop）
            if (!this.applied || current == null) {
                this.fade = 0.0F;
                this.fadingOut = false;
                stop(mc);
                if (this.registered) {
                    MinecraftForge.EVENT_BUS.unregister(this);
                    this.registered = false;
                }
                return;
            }
            this.fadingOut = true;
            this.fade = Math.max(0.0F, this.fade - 0.05F);
            setUniformAll(current, "SRP_Time", elapsed());
            setUniformAll(current, "SRP_Exposure", 1.0F);
            setUniformAll(current, "SRP_Fade", this.fade);
            setUniformAll(current, "SRP_HandLight", 0.0F);
            if (this.fade <= 0.0F) {
                this.fadingOut = false;
                stop(mc);
                if (this.registered) {
                    MinecraftForge.EVENT_BUS.unregister(this);
                    this.registered = false;
                }
            }
            return;
        }

        // 需要加载/切换 shader
        if (!wanted.equals(this.activeShader) || !this.applied || current == null) {
            load(mc, wanted);
            return;
        }

        // 正常运行：淡入 + 喂 uniform
        this.fadingOut = false;
        this.fade = Math.min(1.0F, this.fade + 0.035F);

        int w = mc.displayWidth;
        int h = mc.displayHeight;
        if ((w != this.lastW || h != this.lastH) && er.getShaderGroup() != null) {
            er.getShaderGroup().createBindFramebuffers(w, h);
            this.lastW = w;
            this.lastH = h;
        }

        ShaderGroup sg = er.getShaderGroup();
        if (sg != null) {
            setUniformAll(sg, "SRP_Time", elapsed());
            setUniformAll(sg, "SRP_Exposure", 1.0F);
            setUniformAll(sg, "SRP_Fade", this.fade);
            setUniformAll(sg, "SRP_HandLight", 0.0F);
        }
    }

    private float elapsed() {
        return (float) ((System.nanoTime() - this.startNs) / 1.0E9D);
    }

    /** 加载 shader（照抄 SRP load：先停旧的，loadShader，建帧缓冲）。 */
    private void load(Minecraft mc, ResourceLocation shader) {
        long now = System.currentTimeMillis();
        if (now < this.nextRetryMs) return;

        try {
            EntityRenderer er = mc.entityRenderer;
            if (er.getShaderGroup() != null) {
                er.stopUseShader();
            }
            er.loadShader(shader);

            ShaderGroup sg = er.getShaderGroup();
            if (sg != null) {
                int w = mc.displayWidth;
                int h = mc.displayHeight;
                sg.createBindFramebuffers(w, h);
                this.lastW = w;
                this.lastH = h;
                this.applied = true;
                this.activeShader = shader;
                this.startNs = System.nanoTime();
                this.fade = 0.0F; // 从 0 淡入
                LOG.info("[DOTH Filter] loaded " + shader);
            } else {
                this.applied = false;
                this.activeShader = null;
            }
        } catch (Throwable t) {
            this.nextRetryMs = System.currentTimeMillis() + 2000L;
            this.applied = false;
            this.activeShader = null;
            LOG.error("[DOTH Filter] loadShader failed", t);
        }
    }

    private void stop(Minecraft mc) {
        if (mc == null || mc.entityRenderer == null) return;
        ShaderGroup current = mc.entityRenderer.getShaderGroup();
        if (current != null && this.applied) {
            mc.entityRenderer.stopUseShader();
            LOG.info("[DOTH Filter] stopUseShader()");
        }
        this.applied = false;
        this.activeShader = null;
        this.fade = 0.0F;
        this.fadingOut = false;
    }

    // ===================== Shader uniform 工具（照抄 SRP） =====================

    private static List<Shader> getShaders(ShaderGroup sg) {
        try {
            if (F_LIST_SHADERS == null) {
                F_LIST_SHADERS = ReflectionHelper.findField(ShaderGroup.class, "listShaders", "field_148031_d");
                F_LIST_SHADERS.setAccessible(true);
            }
            return (List<Shader>) F_LIST_SHADERS.get(sg);
        } catch (Throwable t) {
            return null;
        }
    }

    private static void setUniformAll(ShaderGroup sg, String name, float v) {
        try {
            List<Shader> shaders = getShaders(sg);
            if (shaders == null) return;
            for (Shader s : shaders) {
                if (s == null) continue;
                ShaderUniform u = s.getShaderManager().getShaderUniform(name);
                if (u != null) u.set(v);
            }
        } catch (Throwable ignored) {
        }
    }
}
