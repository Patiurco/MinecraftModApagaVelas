package io.github.patiurco.apagavelas.client;

import io.github.patiurco.apagavelas.ApagavelasMod;
import io.github.patiurco.apagavelas.beast.Beast;
import io.github.patiurco.apagavelas.beast.Moth;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Geometría generada; las animaciones se calculan en setupAnim. */
public class MothModel extends HierarchicalModel<Moth> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(ApagavelasMod.MODID, "moth"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart ant_l;
    private final ModelPart ant_r;
    private final ModelPart wing_l;
    private final ModelPart wing_r;
    private final ModelPart hind_l;
    private final ModelPart hind_r;
    private final ModelPart legs;
    private final ModelPart e_top_l;
    private final ModelPart e_top_r;
    private final ModelPart e_tail_l;
    private final ModelPart e_tail_r;
    private final ModelPart e_crown;

    public MothModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.ant_l = root.getChild("head").getChild("ant_l");
        this.ant_r = root.getChild("head").getChild("ant_r");
        this.wing_l = root.getChild("wing_l");
        this.wing_r = root.getChild("wing_r");
        this.hind_l = root.getChild("hind_l");
        this.hind_r = root.getChild("hind_r");
        this.legs = root.getChild("legs");
        this.e_top_l = root.getChild("e_top_l");
        this.e_top_r = root.getChild("e_top_r");
        this.e_tail_l = root.getChild("e_tail_l");
        this.e_tail_r = root.getChild("e_tail_r");
        this.e_crown = root.getChild("head").getChild("e_crown");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(72, 0).addBox(-3F, -3F, -4F, 6, 6, 8)
                        .texOffs(100, 0).addBox(-2F, -2F, 4F, 4, 5, 7)
                        .texOffs(52, 39).addBox(-1F, -1F, 11F, 2, 3, 4),
                PartPose.offsetAndRotation(0F, 14F, 0F, 0F, 0F, 0F));
        PartDefinition p_head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 17).addBox(-3F, -3F, -5F, 6, 6, 5)
                        .texOffs(64, 49).addBox(-3.5F, -2F, -5.5F, 2, 3, 1)
                        .texOffs(70, 49).addBox(1.5F, -2F, -5.5F, 2, 3, 1),
                PartPose.offsetAndRotation(0F, 13F, -4F, 0F, 0F, 0F));
        PartDefinition p_ant_l = p_head.addOrReplaceChild("ant_l",
                CubeListBuilder.create()
                        .texOffs(40, 39).addBox(-0.5F, -8F, -0.5F, 1, 8, 1)
                        .texOffs(76, 49).addBox(-1.5F, -10F, -0.5F, 3, 2, 1),
                PartPose.offsetAndRotation(2F, -3F, -3F, 0.4F, 0F, 0.5F));
        PartDefinition p_ant_r = p_head.addOrReplaceChild("ant_r",
                CubeListBuilder.create()
                        .texOffs(44, 39).addBox(-0.5F, -8F, -0.5F, 1, 8, 1)
                        .texOffs(84, 49).addBox(-1.5F, -10F, -0.5F, 3, 2, 1),
                PartPose.offsetAndRotation(-2F, -3F, -3F, 0.4F, 0F, -0.5F));
        PartDefinition p_wing_l = root.addOrReplaceChild("wing_l",
                CubeListBuilder.create()
                        .texOffs(22, 17).addBox(0F, -0.5F, -6F, 17, 1, 10),
                PartPose.offsetAndRotation(3F, 12F, -1F, 0F, 0F, 0F));
        PartDefinition p_wing_r = root.addOrReplaceChild("wing_r",
                CubeListBuilder.create()
                        .texOffs(0, 28).addBox(-17F, -0.5F, -6F, 17, 1, 10),
                PartPose.offsetAndRotation(-3F, 12F, -1F, 0F, 0F, 0F));
        PartDefinition p_hind_l = root.addOrReplaceChild("hind_l",
                CubeListBuilder.create()
                        .texOffs(54, 28).addBox(0F, -0.5F, -2F, 11, 1, 9),
                PartPose.offsetAndRotation(3F, 14F, 3F, 0F, 0F, 0F));
        PartDefinition p_hind_r = root.addOrReplaceChild("hind_r",
                CubeListBuilder.create()
                        .texOffs(0, 39).addBox(-11F, -0.5F, -2F, 11, 1, 9),
                PartPose.offsetAndRotation(-3F, 14F, 3F, 0F, 0F, 0F));
        PartDefinition p_legs = root.addOrReplaceChild("legs",
                CubeListBuilder.create()
                        .texOffs(40, 49).addBox(-3F, 0F, -2F, 1, 5, 1)
                        .texOffs(44, 49).addBox(2F, 0F, -2F, 1, 5, 1)
                        .texOffs(48, 49).addBox(-3F, 0F, 2F, 1, 5, 1)
                        .texOffs(52, 49).addBox(2F, 0F, 2F, 1, 5, 1),
                PartPose.offsetAndRotation(0F, 17F, -1F, 0F, 0F, 0F));
        PartDefinition p_e_top_l = root.addOrReplaceChild("e_top_l",
                CubeListBuilder.create()
                        .texOffs(64, 39).addBox(0F, -0.5F, -7F, 14, 1, 6),
                PartPose.offsetAndRotation(3F, 10F, -2F, 0F, 0F, -0.6F));
        PartDefinition p_e_top_r = root.addOrReplaceChild("e_top_r",
                CubeListBuilder.create()
                        .texOffs(0, 49).addBox(-14F, -0.5F, -7F, 14, 1, 6),
                PartPose.offsetAndRotation(-3F, 10F, -2F, 0F, 0F, 0.6F));
        PartDefinition p_e_tail_l = root.addOrReplaceChild("e_tail_l",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-1F, 0F, 0F, 2, 1, 16),
                PartPose.offsetAndRotation(2F, 15F, 10F, -0.25F, 0.2F, 0F));
        PartDefinition p_e_tail_r = root.addOrReplaceChild("e_tail_r",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-1F, 0F, 0F, 2, 1, 16),
                PartPose.offsetAndRotation(-2F, 15F, 10F, -0.25F, -0.2F, 0F));
        PartDefinition p_e_crown = p_head.addOrReplaceChild("e_crown",
                CubeListBuilder.create()
                        .texOffs(92, 49).addBox(-5F, -1F, 0F, 10, 1, 1)
                        .texOffs(56, 49).addBox(-5F, -6F, 0F, 1, 5, 1)
                        .texOffs(60, 49).addBox(4F, -6F, 0F, 1, 5, 1)
                        .texOffs(48, 39).addBox(-0.5F, -9F, 0F, 1, 8, 1),
                PartPose.offsetAndRotation(0F, -6F, -2F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(Moth mob, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        e_top_l.visible = mob.isElder();
        e_top_r.visible = mob.isElder();
        e_tail_l.visible = mob.isElder();
        e_tail_r.visible = mob.isElder();
        e_crown.visible = mob.isElder();
        boolean stunned = mob.getMove() == Beast.STUNNED;
        float flap = stunned ? 0.1F : Mth.sin(age * (mob.getMove() > 0 ? 1.4F : 0.8F)) * 0.55F;
        wing_l.zRot = -flap;
        wing_r.zRot = flap;
        hind_l.zRot = -flap * 0.7F;
        hind_r.zRot = flap * 0.7F;
        e_top_l.zRot -= flap * 0.8F;
        e_top_r.zRot += flap * 0.8F;
        ant_l.xRot += Mth.sin(age * 0.2F) * 0.15F;
        ant_r.xRot += Mth.cos(age * 0.2F) * 0.15F;
        e_tail_l.yRot += Mth.sin(age * 0.25F) * 0.2F;
        e_tail_r.yRot += Mth.sin(age * 0.25F + 1) * 0.2F;
        if (mob.getMove() == 1) {
            body.xRot = 0.4F;
        }
    }
}
