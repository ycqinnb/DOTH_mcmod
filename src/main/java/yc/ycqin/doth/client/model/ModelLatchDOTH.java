package yc.ycqin.doth.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import yc.ycqin.doth.common.entity.EntityLatchDOTH;

import javax.annotation.Nonnull;

/**
 * 寄染索主模型
 * 完整复制自 srpcotesia 的 ModelLatch
 */
public class ModelLatchDOTH extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer core;
    private final ModelRenderer spikes;
    private final ModelRenderer tooth2_r1;
    private final ModelRenderer tooth3_r1;
    private final ModelRenderer tooth4_r1;
    private final ModelRenderer tooth5_r1;
    private final ModelRenderer tooth6_r1;
    private final ModelRenderer tooth7_r1;
    private final ModelRenderer tooth8_r1;
    private final ModelRenderer tooth9_r1;
    private final ModelRenderer tooth10_r1;
    private final ModelRenderer tooth11_r1;
    private final ModelRenderer tooth12_r1;
    private final ModelRenderer tooth12_r2;
    private final ModelRenderer tooth11_r2;
    private final ModelRenderer tooth10_r2;
    private final ModelRenderer tooth9_r2;
    private final ModelRenderer tooth8_r2;
    private final ModelRenderer tooth7_r2;
    private final ModelRenderer tooth6_r2;
    private final ModelRenderer tooth5_r2;
    private final ModelRenderer tooth4_r2;
    private final ModelRenderer tooth3_r2;
    private final ModelRenderer tooth2_r2;
    private final ModelRenderer tooth1_r1;

    public ModelLatchDOTH() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.body = new ModelRenderer(this);
        this.body.setRotationPoint(0.0F, 0.0F, 0.0F);

        this.core = new ModelRenderer(this);
        this.core.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.body.addChild(this.core);
        this.core.cubeList.add(new ModelBox(this.core, 0, 17, -2.0F, -2.0F, -2.0F, 4, 4, 4, 0.0F, false));

        this.spikes = new ModelRenderer(this);
        this.spikes.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.body.addChild(this.spikes);

        this.tooth2_r1 = new ModelRenderer(this);
        this.tooth2_r1.setRotationPoint(-2.9949F, -0.8418F, -0.7417F);
        this.spikes.addChild(this.tooth2_r1);
        setRotationAngle(this.tooth2_r1, -1.377F, 0.3611F, -1.2475F);
        this.tooth2_r1.cubeList.add(new ModelBox(this.tooth2_r1, 0, 0, -0.5F, -0.5F, -4.5F, 1, 1, 7, 0.0F, false));

        this.tooth3_r1 = new ModelRenderer(this);
        this.tooth3_r1.setRotationPoint(-0.3363F, -0.4862F, 0.6019F);
        this.spikes.addChild(this.tooth3_r1);
        setRotationAngle(this.tooth3_r1, -0.8834F, 0.2273F, 1.1793F);
        this.tooth3_r1.cubeList.add(new ModelBox(this.tooth3_r1, 34, 0, -1.0F, -0.5F, 0.5F, 1, 1, 5, 0.0F, false));

        this.tooth4_r1 = new ModelRenderer(this);
        this.tooth4_r1.setRotationPoint(-0.5922F, -2.3852F, -0.2999F);
        this.spikes.addChild(this.tooth4_r1);
        setRotationAngle(this.tooth4_r1, -1.7379F, -1.1029F, -0.3953F);
        this.tooth4_r1.cubeList.add(new ModelBox(this.tooth4_r1, 0, 8, -0.5F, -1.4F, -5.5F, 1, 1, 7, 0.0F, false));

        this.tooth5_r1 = new ModelRenderer(this);
        this.tooth5_r1.setRotationPoint(-0.5922F, -2.3852F, -0.2999F);
        this.spikes.addChild(this.tooth5_r1);
        setRotationAngle(this.tooth5_r1, -0.5338F, -1.3533F, -0.5297F);
        this.tooth5_r1.cubeList.add(new ModelBox(this.tooth5_r1, 16, 17, -0.5F, 2.0F, -5.1F, 1, 1, 6, 0.0F, false));

        this.tooth6_r1 = new ModelRenderer(this);
        this.tooth6_r1.setRotationPoint(0.1404F, -1.4222F, 2.7414F);
        this.spikes.addChild(this.tooth6_r1);
        setRotationAngle(this.tooth6_r1, 2.7547F, -0.1208F, 2.5795F);
        this.tooth6_r1.cubeList.add(new ModelBox(this.tooth6_r1, 18, 0, -0.5F, -0.8F, -4.5F, 1, 1, 6, 0.0F, false));

        this.tooth7_r1 = new ModelRenderer(this);
        this.tooth7_r1.setRotationPoint(-0.3343F, 2.3879F, -0.6992F);
        this.spikes.addChild(this.tooth7_r1);
        setRotationAngle(this.tooth7_r1, -1.0587F, -0.2918F, -3.0106F);
        this.tooth7_r1.cubeList.add(new ModelBox(this.tooth7_r1, 18, 9, -0.5F, 0.3F, -4.5F, 1, 1, 6, 0.0F, false));

        this.tooth8_r1 = new ModelRenderer(this);
        this.tooth8_r1.setRotationPoint(-0.3343F, 2.3879F, -0.6992F);
        this.spikes.addChild(this.tooth8_r1);
        setRotationAngle(this.tooth8_r1, -1.8883F, -0.3848F, 3.013F);
        this.tooth8_r1.cubeList.add(new ModelBox(this.tooth8_r1, 9, 1, -0.5F, -2.5F, -5.5F, 1, 1, 7, 0.0F, false));

        this.tooth9_r1 = new ModelRenderer(this);
        this.tooth9_r1.setRotationPoint(1.7363F, -0.4721F, -1.6655F);
        this.spikes.addChild(this.tooth9_r1);
        setRotationAngle(this.tooth9_r1, -0.7858F, -0.1505F, 1.3007F);
        this.tooth9_r1.cubeList.add(new ModelBox(this.tooth9_r1, 10, 24, -0.5F, -0.5F, -4.5F, 1, 1, 6, 0.0F, false));

        this.tooth10_r1 = new ModelRenderer(this);
        this.tooth10_r1.setRotationPoint(2.4181F, -1.3276F, 1.0203F);
        this.spikes.addChild(this.tooth10_r1);
        setRotationAngle(this.tooth10_r1, -1.2927F, -0.2724F, 1.4285F);
        this.tooth10_r1.cubeList.add(new ModelBox(this.tooth10_r1, 24, 16, 1.1F, 1.0F, -4.5F, 1, 1, 6, 0.0F, false));

        this.tooth11_r1 = new ModelRenderer(this);
        this.tooth11_r1.setRotationPoint(2.2527F, 0.8587F, 1.8159F);
        this.spikes.addChild(this.tooth11_r1);
        setRotationAngle(this.tooth11_r1, -2.1319F, 0.1917F, 1.6735F);
        this.tooth11_r1.cubeList.add(new ModelBox(this.tooth11_r1, 24, 23, -0.5F, -0.5F, -4.5F, 1, 1, 6, 0.0F, false));

        this.tooth12_r1 = new ModelRenderer(this);
        this.tooth12_r1.setRotationPoint(0.9063F, 0.0F, -0.4226F);
        this.spikes.addChild(this.tooth12_r1);
        setRotationAngle(this.tooth12_r1, -0.1553F, 0.3611F, -1.2475F);
        this.tooth12_r1.cubeList.add(new ModelBox(this.tooth12_r1, 34, 8, -0.8F, -1.0F, -6.6F, 1, 1, 5, 0.0F, false));

        this.tooth12_r2 = new ModelRenderer(this);
        this.tooth12_r2.setRotationPoint(0.0F, 0.0F, -1.0F);
        this.spikes.addChild(this.tooth12_r2);
        setRotationAngle(this.tooth12_r2, -2.8349F, -0.089F, -2.1387F);
        this.tooth12_r2.cubeList.add(new ModelBox(this.tooth12_r2, 35, 35, -0.8F, 0.1F, -7.8F, 1, 1, 5, 0.0F, false));

        this.tooth11_r2 = new ModelRenderer(this);
        this.tooth11_r2.setRotationPoint(0.0F, 0.0F, -1.0F);
        this.spikes.addChild(this.tooth11_r2);
        setRotationAngle(this.tooth11_r2, -1.3068F, 0.5169F, -1.8909F);
        this.tooth11_r2.cubeList.add(new ModelBox(this.tooth11_r2, 34, 29, -0.8F, -1.0F, -6.2F, 1, 1, 5, 0.0F, false));

        this.tooth10_r2 = new ModelRenderer(this);
        this.tooth10_r2.setRotationPoint(2.4092F, 1.2967F, -1.2742F);
        this.spikes.addChild(this.tooth10_r2);
        setRotationAngle(this.tooth10_r2, -1.0085F, -0.0107F, 1.9622F);
        this.tooth10_r2.cubeList.add(new ModelBox(this.tooth10_r2, 26, 31, -0.5F, -0.5F, -4.5F, 1, 1, 6, 0.0F, false));

        this.tooth9_r2 = new ModelRenderer(this);
        this.tooth9_r2.setRotationPoint(2.1476F, -0.9694F, -1.7603F);
        this.spikes.addChild(this.tooth9_r2);
        setRotationAngle(this.tooth9_r2, -0.3529F, -0.0211F, 1.2673F);
        this.tooth9_r2.cubeList.add(new ModelBox(this.tooth9_r2, 0, 25, 1.1F, 1.0F, -4.5F, 1, 1, 6, 0.0F, false));

        this.tooth8_r2 = new ModelRenderer(this);
        this.tooth8_r2.setRotationPoint(-0.6818F, -0.5996F, -2.2775F);
        this.spikes.addChild(this.tooth8_r2);
        setRotationAngle(this.tooth8_r2, 0.3153F, 0.3013F, 1.5324F);
        this.tooth8_r2.cubeList.add(new ModelBox(this.tooth8_r2, 0, 32, -0.5F, -0.5F, -4.5F, 1, 1, 6, 0.0F, false));

        this.tooth7_r2 = new ModelRenderer(this);
        this.tooth7_r2.setRotationPoint(-1.1779F, 2.2171F, 0.0075F);
        this.spikes.addChild(this.tooth7_r2);
        setRotationAngle(this.tooth7_r2, -0.7545F, -1.4421F, 2.1308F);
        this.tooth7_r2.cubeList.add(new ModelBox(this.tooth7_r2, 9, 9, -0.5F, -2.5F, -5.5F, 1, 1, 7, 0.0F, false));

        this.tooth6_r2 = new ModelRenderer(this);
        this.tooth6_r2.setRotationPoint(-1.1779F, 2.2171F, 0.0075F);
        this.spikes.addChild(this.tooth6_r2);
        setRotationAngle(this.tooth6_r2, -2.0884F, -1.3815F, -2.2396F);
        this.tooth6_r2.cubeList.add(new ModelBox(this.tooth6_r2, 26, 8, -0.5F, -0.5F, -4.5F, 1, 1, 6, 0.0F, false));

        this.tooth5_r2 = new ModelRenderer(this);
        this.tooth5_r2.setRotationPoint(2.7522F, -0.9589F, 1.0313F);
        this.spikes.addChild(this.tooth5_r2);
        setRotationAngle(this.tooth5_r2, -2.553F, -0.9479F, 2.1802F);
        this.tooth5_r2.cubeList.add(new ModelBox(this.tooth5_r2, 32, 15, -0.5F, -0.8F, -4.5F, 1, 1, 6, 0.0F, false));

        this.tooth4_r2 = new ModelRenderer(this);
        this.tooth4_r2.setRotationPoint(-0.1F, -2.4397F, 0.41F);
        this.spikes.addChild(this.tooth4_r2);
        setRotationAngle(this.tooth4_r2, -1.2471F, 0.3323F, 0.109F);
        this.tooth4_r2.cubeList.add(new ModelBox(this.tooth4_r2, 18, 30, -0.5F, 1.0F, -4.5F, 1, 1, 6, 0.0F, false));

        this.tooth3_r2 = new ModelRenderer(this);
        this.tooth3_r2.setRotationPoint(-0.1F, -2.4397F, 0.41F);
        this.spikes.addChild(this.tooth3_r2);
        setRotationAngle(this.tooth3_r2, -1.9328F, 0.7456F, 0.0684F);
        this.tooth3_r2.cubeList.add(new ModelBox(this.tooth3_r2, 32, 22, -0.5F, -1.4F, -4.5F, 1, 1, 6, 0.0F, false));

        this.tooth2_r2 = new ModelRenderer(this);
        this.tooth2_r2.setRotationPoint(0.4817F, -0.4087F, 0.5591F);
        this.spikes.addChild(this.tooth2_r2);
        setRotationAngle(this.tooth2_r2, 0.3082F, 0.4469F, 1.7976F);
        this.tooth2_r2.cubeList.add(new ModelBox(this.tooth2_r2, 26, 1, -1.0F, -0.5F, 0.5F, 1, 1, 6, 0.0F, false));

        this.tooth1_r1 = new ModelRenderer(this);
        this.tooth1_r1.setRotationPoint(-1.7623F, -1.1655F, 2.4009F);
        this.spikes.addChild(this.tooth1_r1);
        setRotationAngle(this.tooth1_r1, -2.5313F, 0.432F, -1.6122F);
        this.tooth1_r1.cubeList.add(new ModelBox(this.tooth1_r1, 8, 31, -0.5F, -0.5F, -4.5F, 1, 1, 6, 0.0F, false));
    }

    @Override
    public void render(@Nonnull Entity entityIn, float limbSwing, float limbSwingAmount,
                       float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        if (!(entityIn instanceof EntityLatchDOTH)) {
            this.body.render(scale);
            return;
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, 1.35F, 0.0F);
        float distance = 2.0F;

        EntityLatchDOTH latch = (EntityLatchDOTH) entityIn;
        EntityPlayer owner = latch.getOwner();
        if (owner != null && latch.getVictim() == null) {
            double y = owner.posY + (owner.height * 0.6F);
            distance = (float) latch.getPositionVector()
                    .distanceTo(new net.minecraft.util.math.Vec3d(owner.posX, y, owner.posZ));
        }
        if (distance < 1.9D) {
            scale *= distance / 2.0F + 0.1F;
        }

        scale += MathHelper.sin(ageInTicks) * 0.002F;
        scale = Math.abs(scale);
        this.body.render(scale);
        GlStateManager.popMatrix();
    }

    public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
        modelRenderer.rotateAngleX = x;
        modelRenderer.rotateAngleY = y;
        modelRenderer.rotateAngleZ = z;
    }
}
