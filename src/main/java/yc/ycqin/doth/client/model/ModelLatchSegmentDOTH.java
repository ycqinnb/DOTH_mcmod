package yc.ycqin.doth.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

import javax.annotation.Nonnull;

/**
 * 寄染索分段模型
 * 完整复制自 srpcotesia 的 ModelLatchSegment
 */
public class ModelLatchSegmentDOTH extends ModelBase {

    private final ModelRenderer body;
    private final ModelRenderer core;
    private final ModelRenderer spikes;
    private final ModelRenderer tooth11_r1;
    private final ModelRenderer tooth10_r1;
    private final ModelRenderer tooth9_r1;
    private final ModelRenderer tooth8_r1;
    private final ModelRenderer tooth7_r1;
    private final ModelRenderer tooth6_r1;
    private final ModelRenderer tooth5_r1;
    private final ModelRenderer tooth4_r1;
    private final ModelRenderer tooth3_r1;
    private final ModelRenderer tooth2_r1;
    private final ModelRenderer tooth1_r1;
    public float pulseAdd;

    public ModelLatchSegmentDOTH() {
        this(0.0F);
    }

    public ModelLatchSegmentDOTH(float pulseAdd) {
        this.textureWidth = 32;
        this.textureHeight = 32;
        this.pulseAdd = pulseAdd;

        this.body = new ModelRenderer(this);
        this.body.setRotationPoint(0.0F, 0.0F, 0.0F);

        this.core = new ModelRenderer(this);
        this.core.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.body.addChild(this.core);
        this.core.cubeList.add(new ModelBox(this.core, 0, 0, -2.0F, -2.0F, -2.0F, 4, 4, 4, 0.0F, false));

        this.spikes = new ModelRenderer(this);
        this.spikes.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.body.addChild(this.spikes);

        this.tooth11_r1 = new ModelRenderer(this);
        this.tooth11_r1.setRotationPoint(0.0F, 0.0F, -1.0F);
        this.spikes.addChild(this.tooth11_r1);
        setRotationAngle(this.tooth11_r1, -1.3968F, 0.432F, -1.6122F);
        this.tooth11_r1.cubeList.add(new ModelBox(this.tooth11_r1, 17, 1, -0.8F, -1.0F, -4.2F, 1, 1, 3, 0.0F, false));

        this.tooth10_r1 = new ModelRenderer(this);
        this.tooth10_r1.setRotationPoint(2.4092F, 1.2967F, -1.2742F);
        this.spikes.addChild(this.tooth10_r1);
        setRotationAngle(this.tooth10_r1, -1.0085F, -0.0107F, 1.9622F);
        this.tooth10_r1.cubeList.add(new ModelBox(this.tooth10_r1, 0, 8, -0.5F, -0.5F, -1.5F, 1, 1, 3, 0.0F, false));

        this.tooth9_r1 = new ModelRenderer(this);
        this.tooth9_r1.setRotationPoint(2.1476F, -0.9694F, -1.7603F);
        this.spikes.addChild(this.tooth9_r1);
        setRotationAngle(this.tooth9_r1, -0.1793F, 0.0101F, 1.439F);
        this.tooth9_r1.cubeList.add(new ModelBox(this.tooth9_r1, 13, 5, 1.1F, 1.0F, -1.5F, 1, 1, 3, 0.0F, false));

        this.tooth8_r1 = new ModelRenderer(this);
        this.tooth8_r1.setRotationPoint(-0.6818F, -0.5996F, -2.2775F);
        this.spikes.addChild(this.tooth8_r1);
        setRotationAngle(this.tooth8_r1, 0.3007F, 0.0101F, 1.439F);
        this.tooth8_r1.cubeList.add(new ModelBox(this.tooth8_r1, 8, 12, -0.5F, -0.5F, -1.5F, 1, 1, 3, 0.0F, false));

        this.tooth7_r1 = new ModelRenderer(this);
        this.tooth7_r1.setRotationPoint(-1.1779F, 2.2171F, 0.0075F);
        this.spikes.addChild(this.tooth7_r1);
        setRotationAngle(this.tooth7_r1, -0.7545F, -1.4421F, 2.1308F);
        this.tooth7_r1.cubeList.add(new ModelBox(this.tooth7_r1, 0, 12, -0.5F, -2.5F, -1.5F, 1, 1, 3, 0.0F, false));

        this.tooth6_r1 = new ModelRenderer(this);
        this.tooth6_r1.setRotationPoint(-1.1779F, 2.2171F, 0.0075F);
        this.spikes.addChild(this.tooth6_r1);
        setRotationAngle(this.tooth6_r1, -2.0884F, -1.3815F, -2.2396F);
        this.tooth6_r1.cubeList.add(new ModelBox(this.tooth6_r1, 12, 0, -0.5F, -0.5F, -1.5F, 1, 1, 3, 0.0F, false));

        this.tooth5_r1 = new ModelRenderer(this);
        this.tooth5_r1.setRotationPoint(2.7522F, -0.9589F, 1.0313F);
        this.spikes.addChild(this.tooth5_r1);
        setRotationAngle(this.tooth5_r1, -2.553F, -0.9479F, 2.1802F);
        this.tooth5_r1.cubeList.add(new ModelBox(this.tooth5_r1, 8, 8, -0.5F, -0.8F, -1.5F, 1, 1, 3, 0.0F, false));

        this.tooth4_r1 = new ModelRenderer(this);
        this.tooth4_r1.setRotationPoint(-0.1F, -2.4397F, 0.41F);
        this.spikes.addChild(this.tooth4_r1);
        setRotationAngle(this.tooth4_r1, -1.2471F, 0.3323F, 0.109F);
        this.tooth4_r1.cubeList.add(new ModelBox(this.tooth4_r1, 13, 9, -0.5F, 1.0F, -1.5F, 1, 1, 3, 0.0F, false));

        this.tooth3_r1 = new ModelRenderer(this);
        this.tooth3_r1.setRotationPoint(-0.1F, -2.4397F, 0.41F);
        this.spikes.addChild(this.tooth3_r1);
        setRotationAngle(this.tooth3_r1, -2.0944F, 0.0F, 0.0F);
        this.tooth3_r1.cubeList.add(new ModelBox(this.tooth3_r1, 13, 13, -0.5F, -1.4F, -1.5F, 1, 1, 3, 0.0F, false));

        this.tooth2_r1 = new ModelRenderer(this);
        this.tooth2_r1.setRotationPoint(0.4817F, -0.4087F, 0.5591F);
        this.spikes.addChild(this.tooth2_r1);
        setRotationAngle(this.tooth2_r1, 0.3082F, 0.4469F, 1.7976F);
        this.tooth2_r1.cubeList.add(new ModelBox(this.tooth2_r1, 0, 16, -1.0F, -0.5F, 0.5F, 1, 1, 3, 0.0F, false));

        this.tooth1_r1 = new ModelRenderer(this);
        this.tooth1_r1.setRotationPoint(-1.7623F, -1.1655F, 2.4009F);
        this.spikes.addChild(this.tooth1_r1);
        setRotationAngle(this.tooth1_r1, -2.3131F, 0.432F, -1.6122F);
        this.tooth1_r1.cubeList.add(new ModelBox(this.tooth1_r1, 8, 16, -0.5F, -0.5F, -1.5F, 1, 1, 3, 0.0F, false));
    }

    @Override
    public void render(@Nonnull Entity entityIn, float limbSwing, float limbSwingAmount,
                       float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        this.body.render(scale + MathHelper.sin(ageInTicks + this.pulseAdd + 1.0F) * 0.002F);
    }

    public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
        modelRenderer.rotateAngleX = x;
        modelRenderer.rotateAngleY = y;
        modelRenderer.rotateAngleZ = z;
    }
}
