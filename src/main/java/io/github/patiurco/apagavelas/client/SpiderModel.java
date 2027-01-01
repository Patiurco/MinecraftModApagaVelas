package io.github.patiurco.apagavelas.client;

import io.github.patiurco.apagavelas.ApagavelasMod;
import io.github.patiurco.apagavelas.beast.Beast;
import io.github.patiurco.apagavelas.beast.SpiderKin;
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
public class SpiderModel<T extends SpiderKin> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(ApagavelasMod.MODID, "spider"), "main");

    private final ModelPart root;
    private final ModelPart thorax;
    private final ModelPart head;
    private final ModelPart fang_l;
    private final ModelPart fang_r;
    private final ModelPart palp_l;
    private final ModelPart palp_r;
    private final ModelPart abdomen;
    private final ModelPart leg_l0;
    private final ModelPart shin_l0;
    private final ModelPart leg_l1;
    private final ModelPart shin_l1;
    private final ModelPart leg_l2;
    private final ModelPart shin_l2;
    private final ModelPart leg_l3;
    private final ModelPart shin_l3;
    private final ModelPart leg_r0;
    private final ModelPart shin_r0;
    private final ModelPart leg_r1;
    private final ModelPart shin_r1;
    private final ModelPart leg_r2;
    private final ModelPart shin_r2;
    private final ModelPart leg_r3;
    private final ModelPart shin_r3;
    private final ModelPart e_crown;
    private final ModelPart e_mand_l;
    private final ModelPart e_mand_r;
    private final ModelPart e_sac;
    private final ModelPart e_spike_l;
    private final ModelPart e_spike_r;

    public SpiderModel(ModelPart root) {
        this.root = root;
        this.thorax = root.getChild("thorax");
        this.head = root.getChild("head");
        this.fang_l = root.getChild("head").getChild("fang_l");
        this.fang_r = root.getChild("head").getChild("fang_r");
        this.palp_l = root.getChild("head").getChild("palp_l");
        this.palp_r = root.getChild("head").getChild("palp_r");
        this.abdomen = root.getChild("abdomen");
        this.leg_l0 = root.getChild("leg_l0");
        this.shin_l0 = root.getChild("leg_l0").getChild("shin_l0");
        this.leg_l1 = root.getChild("leg_l1");
        this.shin_l1 = root.getChild("leg_l1").getChild("shin_l1");
        this.leg_l2 = root.getChild("leg_l2");
        this.shin_l2 = root.getChild("leg_l2").getChild("shin_l2");
        this.leg_l3 = root.getChild("leg_l3");
        this.shin_l3 = root.getChild("leg_l3").getChild("shin_l3");
        this.leg_r0 = root.getChild("leg_r0");
        this.shin_r0 = root.getChild("leg_r0").getChild("shin_r0");
        this.leg_r1 = root.getChild("leg_r1");
        this.shin_r1 = root.getChild("leg_r1").getChild("shin_r1");
        this.leg_r2 = root.getChild("leg_r2");
        this.shin_r2 = root.getChild("leg_r2").getChild("shin_r2");
        this.leg_r3 = root.getChild("leg_r3");
        this.shin_r3 = root.getChild("leg_r3").getChild("shin_r3");
        this.e_crown = root.getChild("head").getChild("e_crown");
        this.e_mand_l = root.getChild("head").getChild("e_mand_l");
        this.e_mand_r = root.getChild("head").getChild("e_mand_r");
        this.e_sac = root.getChild("abdomen").getChild("e_sac");
        this.e_spike_l = root.getChild("abdomen").getChild("e_spike_l");
        this.e_spike_r = root.getChild("abdomen").getChild("e_spike_r");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_thorax = root.addOrReplaceChild("thorax",
                CubeListBuilder.create()
                        .texOffs(50, 0).addBox(-4F, -3F, -5F, 8, 6, 9)
                        .texOffs(46, 23).addBox(-3F, -4F, -3F, 6, 1, 5),
                PartPose.offsetAndRotation(0F, 17F, 0F, 0F, 0F, 0F));
        PartDefinition p_head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(116, 0).addBox(-4F, -4F, -6F, 8, 7, 6)
                        .texOffs(16, 23).addBox(-3F, -5F, -6.5F, 6, 6, 1)
                        .texOffs(196, 31).addBox(-2F, -3F, -7F, 1, 2, 1)
                        .texOffs(200, 31).addBox(1F, -3F, -7F, 1, 2, 1)
                        .texOffs(204, 31).addBox(-1F, -5F, -7F, 2, 1, 1)
                        .texOffs(210, 31).addBox(-3F, -1F, -7F, 1, 1, 1)
                        .texOffs(214, 31).addBox(2F, -1F, -7F, 1, 1, 1),
                PartPose.offsetAndRotation(0F, 16F, -5F, 0F, 0F, 0F));
        PartDefinition p_fang_l = p_head.addOrReplaceChild("fang_l",
                CubeListBuilder.create()
                        .texOffs(30, 23).addBox(-0.5F, 0F, -0.5F, 2, 5, 2),
                PartPose.offsetAndRotation(1.5F, 2F, -6F, -0.25F, 0F, 0.15F));
        PartDefinition p_fang_r = p_head.addOrReplaceChild("fang_r",
                CubeListBuilder.create()
                        .texOffs(38, 23).addBox(-1.5F, 0F, -0.5F, 2, 5, 2),
                PartPose.offsetAndRotation(-1.5F, 2F, -6F, -0.25F, 0F, -0.15F));
        PartDefinition p_palp_l = p_head.addOrReplaceChild("palp_l",
                CubeListBuilder.create()
                        .texOffs(94, 23).addBox(-0.5F, 0F, -4F, 1, 1, 4)
                        .texOffs(104, 23).addBox(-0.5F, 0F, -5F, 1, 4, 1),
                PartPose.offsetAndRotation(3F, 1F, -6F, 0.3F, -0.4F, 0F));
        PartDefinition p_palp_r = p_head.addOrReplaceChild("palp_r",
                CubeListBuilder.create()
                        .texOffs(108, 23).addBox(-0.5F, 0F, -4F, 1, 1, 4)
                        .texOffs(118, 23).addBox(-0.5F, 0F, -5F, 1, 4, 1),
                PartPose.offsetAndRotation(-3F, 1F, -6F, 0.3F, 0.4F, 0F));
        PartDefinition p_abdomen = root.addOrReplaceChild("abdomen",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6F, -6F, 0F, 12, 10, 13)
                        .texOffs(168, 0).addBox(-4F, -8F, 3F, 8, 2, 7)
                        .texOffs(122, 23).addBox(-2F, -9F, 4F, 4, 1, 4)
                        .texOffs(68, 23).addBox(-1F, -2F, 13F, 2, 3, 3),
                PartPose.offsetAndRotation(0F, 15F, 4F, 0.18F, 0F, 0F));
        PartDefinition p_leg_l0 = root.addOrReplaceChild("leg_l0",
                CubeListBuilder.create()
                        .texOffs(138, 23).addBox(0F, -1F, -1F, 9, 2, 2),
                PartPose.offsetAndRotation(3.5F, 17F, -4F, 0F, 0.75F, -0.6F));
        PartDefinition p_shin_l0 = p_leg_l0.addOrReplaceChild("shin_l0",
                CubeListBuilder.create()
                        .texOffs(218, 31).addBox(0F, -0.5F, -0.5F, 13, 1, 1)
                        .texOffs(160, 23).addBox(0.5F, -1F, -1F, 3, 2, 2),
                PartPose.offsetAndRotation(9F, 0F, 0F, 0F, 0F, 1.8F));
        PartDefinition p_leg_l1 = root.addOrReplaceChild("leg_l1",
                CubeListBuilder.create()
                        .texOffs(170, 23).addBox(0F, -1F, -1F, 9, 2, 2),
                PartPose.offsetAndRotation(3.5F, 17F, -1.5F, 0F, 0.25F, -0.6F));
        PartDefinition p_shin_l1 = p_leg_l1.addOrReplaceChild("shin_l1",
                CubeListBuilder.create()
                        .texOffs(0, 35).addBox(0F, -0.5F, -0.5F, 12, 1, 1)
                        .texOffs(192, 23).addBox(0.5F, -1F, -1F, 3, 2, 2),
                PartPose.offsetAndRotation(9F, 0F, 0F, 0F, 0F, 1.8F));
        PartDefinition p_leg_l2 = root.addOrReplaceChild("leg_l2",
                CubeListBuilder.create()
                        .texOffs(202, 23).addBox(0F, -1F, -1F, 9, 2, 2),
                PartPose.offsetAndRotation(3.5F, 17F, 1F, 0F, -0.25F, -0.6F));
        PartDefinition p_shin_l2 = p_leg_l2.addOrReplaceChild("shin_l2",
                CubeListBuilder.create()
                        .texOffs(26, 35).addBox(0F, -0.5F, -0.5F, 12, 1, 1)
                        .texOffs(224, 23).addBox(0.5F, -1F, -1F, 3, 2, 2),
                PartPose.offsetAndRotation(9F, 0F, 0F, 0F, 0F, 1.8F));
        PartDefinition p_leg_l3 = root.addOrReplaceChild("leg_l3",
                CubeListBuilder.create()
                        .texOffs(0, 31).addBox(0F, -1F, -1F, 10, 2, 2),
                PartPose.offsetAndRotation(3.5F, 17F, 3F, 0F, -0.75F, -0.6F));
        PartDefinition p_shin_l3 = p_leg_l3.addOrReplaceChild("shin_l3",
                CubeListBuilder.create()
                        .texOffs(52, 35).addBox(0F, -0.5F, -0.5F, 13, 1, 1)
                        .texOffs(24, 31).addBox(0.5F, -1F, -1F, 3, 2, 2),
                PartPose.offsetAndRotation(10F, 0F, 0F, 0F, 0F, 1.8F));
        PartDefinition p_leg_r0 = root.addOrReplaceChild("leg_r0",
                CubeListBuilder.create()
                        .texOffs(34, 31).addBox(-9F, -1F, -1F, 9, 2, 2),
                PartPose.offsetAndRotation(-3.5F, 17F, -4F, 0F, -0.75F, 0.6F));
        PartDefinition p_shin_r0 = p_leg_r0.addOrReplaceChild("shin_r0",
                CubeListBuilder.create()
                        .texOffs(80, 35).addBox(-13F, -0.5F, -0.5F, 13, 1, 1)
                        .texOffs(56, 31).addBox(-1.5F, -1F, -1F, 3, 2, 2),
                PartPose.offsetAndRotation(-9F, 0F, 0F, 0F, 0F, -1.8F));
        PartDefinition p_leg_r1 = root.addOrReplaceChild("leg_r1",
                CubeListBuilder.create()
                        .texOffs(66, 31).addBox(-9F, -1F, -1F, 9, 2, 2),
                PartPose.offsetAndRotation(-3.5F, 17F, -1.5F, 0F, -0.25F, 0.6F));
        PartDefinition p_shin_r1 = p_leg_r1.addOrReplaceChild("shin_r1",
                CubeListBuilder.create()
                        .texOffs(108, 35).addBox(-12F, -0.5F, -0.5F, 12, 1, 1)
                        .texOffs(88, 31).addBox(-1.5F, -1F, -1F, 3, 2, 2),
                PartPose.offsetAndRotation(-9F, 0F, 0F, 0F, 0F, -1.8F));
        PartDefinition p_leg_r2 = root.addOrReplaceChild("leg_r2",
                CubeListBuilder.create()
                        .texOffs(98, 31).addBox(-9F, -1F, -1F, 9, 2, 2),
                PartPose.offsetAndRotation(-3.5F, 17F, 1F, 0F, 0.25F, 0.6F));
        PartDefinition p_shin_r2 = p_leg_r2.addOrReplaceChild("shin_r2",
                CubeListBuilder.create()
                        .texOffs(134, 35).addBox(-12F, -0.5F, -0.5F, 12, 1, 1)
                        .texOffs(120, 31).addBox(-1.5F, -1F, -1F, 3, 2, 2),
                PartPose.offsetAndRotation(-9F, 0F, 0F, 0F, 0F, -1.8F));
        PartDefinition p_leg_r3 = root.addOrReplaceChild("leg_r3",
                CubeListBuilder.create()
                        .texOffs(130, 31).addBox(-10F, -1F, -1F, 10, 2, 2),
                PartPose.offsetAndRotation(-3.5F, 17F, 3F, 0F, 0.75F, 0.6F));
        PartDefinition p_shin_r3 = p_leg_r3.addOrReplaceChild("shin_r3",
                CubeListBuilder.create()
                        .texOffs(160, 35).addBox(-13F, -0.5F, -0.5F, 13, 1, 1)
                        .texOffs(154, 31).addBox(-1.5F, -1F, -1F, 3, 2, 2),
                PartPose.offsetAndRotation(-10F, 0F, 0F, 0F, 0F, -1.8F));
        PartDefinition p_e_crown = p_head.addOrReplaceChild("e_crown",
                CubeListBuilder.create()
                        .texOffs(164, 31).addBox(-5F, -1F, -1F, 10, 2, 2)
                        .texOffs(0, 23).addBox(-5F, -7F, -1F, 2, 6, 2)
                        .texOffs(8, 23).addBox(3F, -7F, -1F, 2, 6, 2)
                        .texOffs(160, 0).addBox(-1F, -9F, -1F, 2, 8, 2)
                        .texOffs(188, 31).addBox(-1F, -12F, -1F, 2, 2, 2),
                PartPose.offsetAndRotation(0F, -4F, -3F, 0F, 0F, 0F));
        PartDefinition p_e_mand_l = p_head.addOrReplaceChild("e_mand_l",
                CubeListBuilder.create()
                        .texOffs(198, 0).addBox(0F, -1F, -7F, 2, 2, 7),
                PartPose.offsetAndRotation(4F, 1F, -5F, 0.2F, -0.35F, 0F));
        PartDefinition p_e_mand_r = p_head.addOrReplaceChild("e_mand_r",
                CubeListBuilder.create()
                        .texOffs(216, 0).addBox(-2F, -1F, -7F, 2, 2, 7),
                PartPose.offsetAndRotation(-4F, 1F, -5F, 0.2F, 0.35F, 0F));
        PartDefinition p_e_sac = p_abdomen.addOrReplaceChild("e_sac",
                CubeListBuilder.create()
                        .texOffs(84, 0).addBox(-4F, -6F, -3F, 8, 6, 8)
                        .texOffs(78, 23).addBox(-2F, -8F, -1F, 4, 2, 4),
                PartPose.offsetAndRotation(0F, -8F, 6F, 0F, 0F, 0F));
        PartDefinition p_e_spike_l = p_abdomen.addOrReplaceChild("e_spike_l",
                CubeListBuilder.create()
                        .texOffs(144, 0).addBox(-1F, -9F, -1F, 2, 9, 2)
                        .texOffs(234, 0).addBox(-1F, -9F, 5F, 2, 7, 2),
                PartPose.offsetAndRotation(5F, -5F, 3F, 0F, 0F, 0.55F));
        PartDefinition p_e_spike_r = p_abdomen.addOrReplaceChild("e_spike_r",
                CubeListBuilder.create()
                        .texOffs(152, 0).addBox(-1F, -9F, -1F, 2, 9, 2)
                        .texOffs(242, 0).addBox(-1F, -9F, 5F, 2, 7, 2),
                PartPose.offsetAndRotation(-5F, -5F, 3F, 0F, 0F, -0.55F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(T mob, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        e_crown.visible = mob.isElder();
        e_mand_l.visible = mob.isElder();
        e_mand_r.visible = mob.isElder();
        e_sac.visible = mob.isElder();
        e_spike_l.visible = mob.isElder();
        e_spike_r.visible = mob.isElder();
        int move = mob.getMove();
        float t = mob.moveTime(age);
        ModelPart[] legs = {leg_l0, leg_l1, leg_l2, leg_l3, leg_r0, leg_r1, leg_r2, leg_r3};
        ModelPart[] shins = {shin_l0, shin_l1, shin_l2, shin_l3, shin_r0, shin_r1, shin_r2, shin_r3};
        for (int i = 0; i < legs.length; i++) {
            float side = i < 4 ? 1.0F : -1.0F;
            float phase = limbSwing * 1.1F + (i % 2 == 0 ? 0 : Mth.PI) + (i < 4 ? 0 : Mth.PI);
            legs[i].yRot += Mth.cos(phase) * 0.35F * limbSwingAmount;
            legs[i].zRot -= side * Math.max(0, Mth.sin(phase)) * 0.4F * limbSwingAmount;
            legs[i].zRot += side * Mth.sin(age * 0.07F + i) * 0.025F;
        }
        abdomen.xRot += Mth.sin(age * 0.09F) * 0.05F;
        fang_l.zRot += Mth.sin(age * 0.25F) * 0.08F;
        fang_r.zRot -= Mth.sin(age * 0.25F) * 0.08F;
        head.yRot = headYaw * Mth.DEG_TO_RAD * 0.5F;
        float rear = 0;
        if (move == Beast.ALERTED) {
            rear = Mth.sin(Math.min(1.0F, t / 30.0F) * Mth.PI);
        } else if (move == 1 || move == 3) {
            rear = Math.min(1.0F, t / 14.0F) * (t < 24 ? 1.0F : 0.3F);
        } else if (move == 2) {
            rear = t < 18 ? -0.4F : 0.8F;
        } else if (move == 4) {
            abdomen.xScale = 1.0F + Mth.sin(t * 0.7F) * 0.12F;
            abdomen.yScale = abdomen.xScale;
            abdomen.xRot += 0.35F;
        } else if (move == Beast.STUNNED) {
            rear = -0.5F;
        }
        thorax.y -= rear * 2;
        head.y -= rear * 4;
        head.xRot = -rear * 0.5F;
        abdomen.xRot -= rear * 0.2F;
        // Las dos patas delanteras de cada lado se alzan como amenaza.
        legs[0].zRot -= Math.max(0, rear) * 1.0F;
        legs[4].zRot += Math.max(0, rear) * 1.0F;
        legs[1].zRot -= Math.max(0, rear) * 0.4F;
        legs[5].zRot += Math.max(0, rear) * 0.4F;
        shins[0].zRot -= Math.max(0, rear) * 0.6F + Math.max(0, rear) * Mth.sin(age * 0.9F) * 0.25F;
        shins[4].zRot += Math.max(0, rear) * 0.6F + Math.max(0, rear) * Mth.sin(age * 0.9F) * 0.25F;
        if (move == Beast.STUNNED) {
            for (int i = 0; i < legs.length; i++) {
                legs[i].zRot += (i < 4 ? 0.35F : -0.35F);
            }
        }
        e_mand_l.yRot -= Math.max(0, rear) * 0.35F;
        e_mand_r.yRot += Math.max(0, rear) * 0.35F;
        e_sac.yScale = 1.0F + Mth.sin(age * 0.2F) * 0.08F;
    }
}
