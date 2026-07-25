package yc.ycqin.doth.client.model;

import java.util.Arrays;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public abstract class ModelBipedExtended extends ModelBiped {
    private ModelPlayer parent = null;
    private final float[] rotationStore;
    private boolean locked = false;
    private int index = 0;

    public ModelBipedExtended(int texWidth, int texHeight, int pushLength) {
        this.textureWidth = texWidth;
        this.textureHeight = texHeight;
        this.rotationStore = new float[pushLength];
        Arrays.fill(this.rotationStore, 1.0F);
        this.bipedHead = new ModelRenderer(this, 0, 0);
        this.bipedHeadwear = new ModelRenderer(this, 32, 0);
        this.bipedBody = new ModelRenderer(this, 16, 16);
        this.bipedLeftArm = new ModelRenderer(this, 40, 16);
        this.bipedRightArm = new ModelRenderer(this, 40, 16);
        this.bipedRightArm.mirror = true;
        this.bipedLeftLeg = new ModelRenderer(this, 0, 16);
        this.bipedRightLeg = new ModelRenderer(this, 0, 16);
        this.bipedRightLeg.mirror = true;
    }

    protected float pushValue(float angle) {
        if (this.locked) {
            return this.rotationStore[this.index++];
        } else {
            this.rotationStore[this.index++] = angle;
            return angle;
        }
    }

    @ParametersAreNonnullByDefault
    @Override
    public void render(Entity entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        if (entityIn instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entityIn;
            this.index = 0;
            this.applyRotations(player, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
            this.locked = true;
            if (this.parent == null) {
                super.render(entityIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
            } else {
                if (entityIn.isSneaking()) {
                    GlStateManager.translate(0.0F, 0.2F, 0.0F);
                }
                this.renderWithPost(this.bipedBody, this.parent.bipedBody, scale);
                this.renderWithPostShowCheck(this.bipedHead, this.parent.bipedHead, scale);
            }
        }
    }

    protected float interpolateRotation(float prevYawOffset, float yawOffset, float partialTicks) {
        float f;
        for (f = yawOffset - prevYawOffset; f < -180.0F; f += 360.0F) {
        }
        while (f >= 180.0F) {
            f -= 360.0F;
        }
        return prevYawOffset + partialTicks * f;
    }

    protected void applyRotations(EntityPlayer player, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        this.index = 0;
    }

    public void renderWithPost(ModelRenderer modelRenderer, ModelRenderer parentRenderer, float scale) {
        if (!parentRenderer.isHidden && parentRenderer.showModel) {
            this.renderWithPostBrashly(modelRenderer, parentRenderer, scale);
        }
    }

    public void renderWithPostShowCheck(ModelRenderer modelRenderer, ModelRenderer parentRenderer, float scale) {
        if (parentRenderer.showModel) {
            this.renderWithPostBrashly(modelRenderer, parentRenderer, scale);
        }
    }

    public void renderWithPostBrashly(ModelRenderer modelRenderer, ModelRenderer parentRenderer, float scale) {
        boolean tempShowModel = parentRenderer.showModel;
        boolean tempHidden = parentRenderer.isHidden;
        parentRenderer.showModel = true;
        parentRenderer.isHidden = false;
        GlStateManager.pushMatrix();
        parentRenderer.postRender(scale);
        modelRenderer.render(scale);
        GlStateManager.popMatrix();
        parentRenderer.showModel = tempShowModel;
        parentRenderer.isHidden = tempHidden;
    }

    public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
        modelRenderer.rotateAngleX = x;
        modelRenderer.rotateAngleY = y;
        modelRenderer.rotateAngleZ = z;
    }

    public void pushModelPlayer(ModelPlayer model) {
        this.parent = model;
    }

    public void popModelPlayer() {
        this.parent = null;
    }
}

