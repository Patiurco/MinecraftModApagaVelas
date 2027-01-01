package io.github.patiurco.apagavelas.client;

import io.github.patiurco.apagavelas.ApagavelasMod;
import io.github.patiurco.apagavelas.beast.Beast;
import io.github.patiurco.apagavelas.beast.Toad;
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
public class ToadModel<T extends Toad> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(ApagavelasMod.MODID, "toad"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart throat;
    private final ModelPart tongue;
    private final ModelPart arm_l;
    private final ModelPart arm_r;
    private final ModelPart leg_l;
    private final ModelPart leg_r;
    private final ModelPart e_shrine;
    private final ModelPart e_cry_l;
    private final ModelPart e_cry_r;
    private final ModelPart e_eye3;
    private final ModelPart e_horn_l;
    private final ModelPart e_horn_r;

    public ToadModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.jaw = root.getChild("jaw");
        this.throat = root.getChild("throat");
        this.tongue = root.getChild("tongue");
        this.arm_l = root.getChild("arm_l");
        this.arm_r = root.getChild("arm_r");
        this.leg_l = root.getChild("leg_l");
        this.leg_r = root.getChild("leg_r");
        this.e_shrine = root.getChild("body").getChild("e_shrine");
        this.e_cry_l = root.getChild("body").getChild("e_cry_l");
        this.e_cry_r = root.getChild("body").getChild("e_cry_r");
        this.e_eye3 = root.getChild("head").getChild("e_eye3");
        this.e_horn_l = root.getChild("head").getChild("e_horn_l");
        this.e_horn_r = root.getChild("head").getChild("e_horn_r");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-8F, -7F, -6F, 16, 11, 13)
                        .texOffs(214, 24).addBox(-6F, -9F, -3F, 4, 2, 4)
                        .texOffs(244, 24).addBox(2F, -9F, 1F, 3, 2, 3),
                PartPose.offsetAndRotation(0F, 18F, 2F, -0.2F, 0F, 0F));
        PartDefinition p_head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(114, 0).addBox(-7F, -5F, -8F, 14, 6, 8)
                        .texOffs(120, 24).addBox(-6F, -8F, -6F, 4, 4, 4)
                        .texOffs(136, 24).addBox(2F, -8F, -6F, 4, 4, 4)
                        .texOffs(36, 35).addBox(-5F, -7F, -6.5F, 2, 2, 1)
                        .texOffs(42, 35).addBox(3F, -7F, -6.5F, 2, 2, 1),
                PartPose.offsetAndRotation(0F, 14F, -4F, 0F, 0F, 0F));
        PartDefinition p_jaw = root.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(196, 0).addBox(-7F, 0F, -8F, 14, 3, 8),
                PartPose.offsetAndRotation(0F, 15F, -4F, 0F, 0F, 0F));
        PartDefinition p_throat = root.addOrReplaceChild("throat",
                CubeListBuilder.create()
                        .texOffs(46, 24).addBox(-4F, 0F, -2F, 8, 5, 5),
                PartPose.offsetAndRotation(0F, 18F, -8F, 0F, 0F, 0F));
        PartDefinition p_tongue = root.addOrReplaceChild("tongue",
                CubeListBuilder.create()
                        .texOffs(48, 35).addBox(-1.5F, -0.5F, -1F, 3, 1, 2),
                PartPose.offsetAndRotation(0F, 15F, -11F, 0F, 0F, 0F));
        PartDefinition p_arm_l = root.addOrReplaceChild("arm_l",
                CubeListBuilder.create()
                        .texOffs(72, 24).addBox(-1F, 0F, -2F, 4, 5, 4)
                        .texOffs(0, 35).addBox(-1F, 4F, -5F, 5, 1, 4),
                PartPose.offsetAndRotation(7F, 19F, -4F, 0F, 0F, 0F));
        PartDefinition p_arm_r = root.addOrReplaceChild("arm_r",
                CubeListBuilder.create()
                        .texOffs(88, 24).addBox(-3F, 0F, -2F, 4, 5, 4)
                        .texOffs(18, 35).addBox(-4F, 4F, -5F, 5, 1, 4),
                PartPose.offsetAndRotation(-7F, 19F, -4F, 0F, 0F, 0F));
        PartDefinition p_leg_l = root.addOrReplaceChild("leg_l",
                CubeListBuilder.create()
                        .texOffs(58, 0).addBox(-1F, -3F, -4F, 5, 6, 9)
                        .texOffs(152, 24).addBox(0F, 4F, -6F, 6, 1, 6),
                PartPose.offsetAndRotation(8F, 19F, 5F, 0F, 0F, 0F));
        PartDefinition p_leg_r = root.addOrReplaceChild("leg_r",
                CubeListBuilder.create()
                        .texOffs(86, 0).addBox(-4F, -3F, -4F, 5, 6, 9)
                        .texOffs(176, 24).addBox(-6F, 4F, -6F, 6, 1, 6),
                PartPose.offsetAndRotation(-8F, 19F, 5F, 0F, 0F, 0F));
        PartDefinition p_e_shrine = p_body.addOrReplaceChild("e_shrine",
                CubeListBuilder.create()
                        .texOffs(158, 0).addBox(-5F, -3F, -4F, 10, 3, 9)
                        .texOffs(0, 24).addBox(-3F, -9F, -2F, 6, 6, 5)
                        .texOffs(230, 24).addBox(-2F, -12F, -1F, 4, 3, 3)
                        .texOffs(58, 35).addBox(-1F, -7F, -2.5F, 2, 2, 1),
                PartPose.offsetAndRotation(0F, -8F, 1F, 0F, 0F, 0F));
        PartDefinition p_e_cry_l = p_body.addOrReplaceChild("e_cry_l",
                CubeListBuilder.create()
                        .texOffs(22, 24).addBox(-1F, -8F, -1F, 3, 8, 3),
                PartPose.offsetAndRotation(6F, -7F, 2F, 0F, 0F, 0.5F));
        PartDefinition p_e_cry_r = p_body.addOrReplaceChild("e_cry_r",
                CubeListBuilder.create()
                        .texOffs(34, 24).addBox(-2F, -8F, -1F, 3, 8, 3),
                PartPose.offsetAndRotation(-6F, -7F, 2F, 0F, 0F, -0.5F));
        PartDefinition p_e_eye3 = p_head.addOrReplaceChild("e_eye3",
                CubeListBuilder.create()
                        .texOffs(200, 24).addBox(-2F, -3F, -1F, 4, 4, 3)
                        .texOffs(64, 35).addBox(-1F, -2F, -1.5F, 2, 2, 1),
                PartPose.offsetAndRotation(0F, -6F, -5F, 0F, 0F, 0F));
        PartDefinition p_e_horn_l = p_head.addOrReplaceChild("e_horn_l",
                CubeListBuilder.create()
                        .texOffs(104, 24).addBox(0F, -6F, 0F, 2, 7, 2),
                PartPose.offsetAndRotation(6F, -4F, -3F, 0F, 0F, 0.7F));
        PartDefinition p_e_horn_r = p_head.addOrReplaceChild("e_horn_r",
                CubeListBuilder.create()
                        .texOffs(112, 24).addBox(-2F, -6F, 0F, 2, 7, 2),
                PartPose.offsetAndRotation(-6F, -4F, -3F, 0F, 0F, -0.7F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(T mob, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        e_shrine.visible = mob.isElder();
        e_cry_l.visible = mob.isElder();
        e_cry_r.visible = mob.isElder();
        e_eye3.visible = mob.isElder();
        e_horn_l.visible = mob.isElder();
        e_horn_r.visible = mob.isElder();
        int move = mob.getMove();
        float t = mob.moveTime(age);
        throat.zScale = 1.0F + Math.max(0, Mth.sin(age * 0.15F)) * 0.5F;
        float walk = Mth.cos(limbSwing * 0.8F) * limbSwingAmount;
        arm_l.xRot += walk;
        arm_r.xRot -= walk;
        leg_l.xRot -= walk;
        leg_r.xRot += walk;
        float reach = mob.tongueLength(age);
        tongue.visible = reach > 0.05F;
        if (move == 1) {
            if (t < 14) {
                // Anticipación: se agazapa e infla la garganta.
                body.y += t * 0.1F;
                throat.xScale = 1.0F + t * 0.05F;
                throat.yScale = throat.xScale;
            } else if (t < 30) {
                jaw.xRot = 0.55F;
                head.xRot = -0.15F;
                tongue.zScale = Math.max(1.0F, reach * 16.0F / 2.0F);
            } else if (t < Toad.FLING_TICK) {
                float back = (t - 30) / 10.0F;
                head.xRot = -0.9F * back;
                jaw.xRot = -0.5F * back;
                body.xRot -= 0.35F * back;
            } else {
                head.xRot = 0.35F;
                jaw.xRot = 0.8F;
            }
        } else if (move == 2) {
            boolean air = t > 18;
            leg_l.xRot = air ? 1.1F : -0.35F;
            leg_r.xRot = leg_l.xRot;
            arm_l.xRot = air ? -1.0F : 0.2F;
            arm_r.xRot = arm_l.xRot;
        } else if (move == 3 || move == 4) {
            head.xRot = -0.4F + Mth.sin(t * 1.6F) * 0.05F;
            jaw.xRot = t > 22 ? 0.7F : 0.0F;
            throat.xScale = 1.2F + Math.min(t, 24) * 0.04F;
            throat.yScale = throat.xScale;
        } else if (move == Beast.ALERTED) {
            float up = Mth.sin(Math.min(1.0F, t / 30.0F) * Mth.PI);
            head.xRot = -0.6F * up;
            body.y -= 3 * up;
            throat.xScale = 1.0F + up;
            throat.yScale = 1.0F + up;
        } else if (move == Beast.STUNNED) {
            head.xRot = 0.35F;
            jaw.xRot = 0.5F;
            tongue.visible = true;
            tongue.zScale = 4.0F;
            tongue.xRot = 0.6F;
        }
        e_shrine.zRot += Mth.sin(age * 0.06F) * 0.05F;
        e_cry_l.yScale = 1.0F + Mth.sin(age * 0.12F) * 0.12F;
        e_cry_r.yScale = 1.0F + Mth.sin(age * 0.12F + 2) * 0.12F;
    }
}
