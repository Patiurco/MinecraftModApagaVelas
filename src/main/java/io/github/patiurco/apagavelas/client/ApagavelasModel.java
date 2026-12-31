package io.github.patiurco.apagavelas.client;

import io.github.patiurco.apagavelas.Apagavelas;
import io.github.patiurco.apagavelas.ApagavelasMod;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class ApagavelasModel extends HierarchicalModel<Apagavelas> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(ApagavelasMod.MODID, "apagavelas"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart flame;
    private final ModelPart crown;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public ApagavelasModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.flame = head.getChild("flame");
        this.crown = head.getChild("crown");
        this.body = root.getChild("body");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8),
                PartPose.offset(0, 6, 0));
        head.addOrReplaceChild("hood",
                CubeListBuilder.create().texOffs(0, 40).addBox(-4, -8, -4, 8, 8, 8, new CubeDeformation(0.5F)),
                PartPose.ZERO);
        head.addOrReplaceChild("candle",
                CubeListBuilder.create().texOffs(0, 32).addBox(-1, -11.5F, -1, 2, 3, 2),
                PartPose.ZERO);
        head.addOrReplaceChild("flame",
                CubeListBuilder.create().texOffs(10, 32).addBox(-0.5F, -13.5F, -0.5F, 1, 2, 1),
                PartPose.ZERO);
        head.addOrReplaceChild("crown",
                CubeListBuilder.create()
                        .texOffs(0, 32).addBox(-4, -10.5F, -1, 2, 3, 2)
                        .texOffs(0, 32).addBox(2, -10.5F, -1, 2, 3, 2)
                        .texOffs(10, 32).addBox(-3.5F, -12.5F, -0.5F, 1, 2, 1)
                        .texOffs(10, 32).addBox(2.5F, -12.5F, -0.5F, 1, 2, 1),
                PartPose.ZERO);
        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 16).addBox(-4, -10, -2.5F, 8, 10, 5),
                PartPose.offset(0, 16, 0));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(28, 16).addBox(-1.5F, 0, -1.5F, 3, 8, 3),
                PartPose.offset(-2, 16, 0));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(28, 16).mirror().addBox(-1.5F, 0, -1.5F, 3, 8, 3),
                PartPose.offset(2, 16, 0));
        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(42, 16).addBox(-1, -1, -1, 2, 14, 2),
                PartPose.offset(-5, 7, 0));
        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(42, 16).mirror().addBox(-1, -1, -1, 2, 14, 2),
                PartPose.offset(5, 7, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(Apagavelas mob, float limbSwing, float limbSwingAmount, float age,
                          float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        flame.visible = !mob.isCandleOut();
        crown.visible = mob.isElder();
        head.yRot = headYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;

        float swing = Mth.cos(limbSwing * 0.66F) * limbSwingAmount;
        rightLeg.xRot = swing * 1.2F;
        leftLeg.xRot = -swing * 1.2F;
        rightArm.xRot = -swing;
        leftArm.xRot = swing;
        rightArm.zRot = 0.08F + Mth.sin(age * 0.07F) * 0.05F;
        leftArm.zRot = -rightArm.zRot;

        switch (mob.getState()) {
            case Apagavelas.WINDUP -> {
                // Aviso claro: brazos arriba y atrás, temblando.
                rightArm.xRot = 1.0F;
                leftArm.xRot = 1.0F;
                rightArm.zRot = 0.9F;
                leftArm.zRot = -0.9F;
                body.xRot = 0.35F;
                body.z += 3.0F;
                head.z -= 0.5F;
                head.zRot = Mth.sin(age * 2.5F) * 0.12F;
            }
            case Apagavelas.LUNGE -> {
                rightArm.xRot = -1.7F;
                leftArm.xRot = -1.7F;
                rightLeg.xRot = 0.7F;
                leftLeg.xRot = 0.7F;
            }
            case Apagavelas.STUNNED -> {
                head.xRot = 0.7F;
                head.zRot = Mth.sin(age * 0.3F) * 0.25F;
                rightArm.xRot = 0.0F;
                leftArm.xRot = 0.0F;
            }
            case Apagavelas.CAST -> {
                rightArm.xRot = -2.8F + Mth.sin(age * 0.8F) * 0.4F;
                rightArm.zRot = 0.3F;
                leftArm.xRot = -0.6F;
                head.zRot = 0.15F;
            }
            case Apagavelas.VIGIL, Apagavelas.BLACKOUT -> {
                rightArm.xRot = -2.9F;
                leftArm.xRot = -2.9F;
                rightArm.zRot = -0.5F + Mth.sin(age * 0.5F) * 0.2F;
                leftArm.zRot = -rightArm.zRot;
                head.xRot = -0.4F;
            }
            default -> {
                if (mob.onClimbable()) {
                    rightArm.xRot = -2.6F + swing;
                    leftArm.xRot = -2.6F - swing;
                }
            }
        }
        if (attackTime > 0.0F) {
            rightArm.xRot = -2.0F * Mth.sin(attackTime * Mth.PI);
        }
    }
}
