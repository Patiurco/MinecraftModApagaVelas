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
public class MothModel<T extends Moth> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(ApagavelasMod.MODID, "moth"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart ruff;
    private final ModelPart head;
    private final ModelPart ant_l;
    private final ModelPart ant_r;
    private final ModelPart wing_l;
    private final ModelPart wingtip_l;
    private final ModelPart wing_r;
    private final ModelPart wingtip_r;
    private final ModelPart hind_l;
    private final ModelPart hind_r;
    private final ModelPart arm_l;
    private final ModelPart arm_r;
    private final ModelPart tail_l;
    private final ModelPart tail_r;
    private final ModelPart e_crown;
    private final ModelPart e_wing_l;
    private final ModelPart e_wing_r;
    private final ModelPart e_lantern;
    private final ModelPart e_ribbon_l;
    private final ModelPart e_ribbon_r;

    public MothModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.ruff = root.getChild("body").getChild("ruff");
        this.head = root.getChild("head");
        this.ant_l = root.getChild("head").getChild("ant_l");
        this.ant_r = root.getChild("head").getChild("ant_r");
        this.wing_l = root.getChild("wing_l");
        this.wingtip_l = root.getChild("wing_l").getChild("wingtip_l");
        this.wing_r = root.getChild("wing_r");
        this.wingtip_r = root.getChild("wing_r").getChild("wingtip_r");
        this.hind_l = root.getChild("hind_l");
        this.hind_r = root.getChild("hind_r");
        this.arm_l = root.getChild("arm_l");
        this.arm_r = root.getChild("arm_r");
        this.tail_l = root.getChild("tail_l");
        this.tail_r = root.getChild("tail_r");
        this.e_crown = root.getChild("head").getChild("e_crown");
        this.e_wing_l = root.getChild("e_wing_l");
        this.e_wing_r = root.getChild("e_wing_r");
        this.e_lantern = root.getChild("body").getChild("e_lantern");
        this.e_ribbon_l = root.getChild("e_ribbon_l");
        this.e_ribbon_r = root.getChild("e_ribbon_r");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(60, 0).addBox(-3F, -2F, -3F, 6, 9, 5)
                        .texOffs(0, 16).addBox(-2F, 7F, -2F, 4, 5, 4),
                PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F));
        PartDefinition p_ruff = p_body.addOrReplaceChild("ruff",
                CubeListBuilder.create()
                        .texOffs(192, 0).addBox(-5F, -2F, -4F, 10, 3, 7),
                PartPose.offsetAndRotation(0F, -2F, 0F, 0F, 0F, 0F));
        PartDefinition p_head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(122, 0).addBox(-3.5F, -6F, -3F, 7, 6, 6)
                        .texOffs(110, 16).addBox(-2F, -5F, -4F, 4, 4, 1)
                        .texOffs(136, 16).addBox(-1F, -4F, -4.5F, 2, 2, 1),
                PartPose.offsetAndRotation(0F, 9F, -1F, 0F, 0F, 0F));
        PartDefinition p_ant_l = p_head.addOrReplaceChild("ant_l",
                CubeListBuilder.create()
                        .texOffs(226, 0).addBox(-0.5F, -9F, -0.5F, 1, 9, 1)
                        .texOffs(142, 16).addBox(-2F, -11F, -0.5F, 4, 2, 1)
                        .texOffs(162, 16).addBox(-1F, -7F, -0.5F, 3, 1, 1),
                PartPose.offsetAndRotation(2.5F, -6F, -1F, 0F, 0F, 0.5F));
        PartDefinition p_ant_r = p_head.addOrReplaceChild("ant_r",
                CubeListBuilder.create()
                        .texOffs(230, 0).addBox(-0.5F, -9F, -0.5F, 1, 9, 1)
                        .texOffs(152, 16).addBox(-2F, -11F, -0.5F, 4, 2, 1)
                        .texOffs(170, 16).addBox(-2F, -7F, -0.5F, 3, 1, 1),
                PartPose.offsetAndRotation(-2.5F, -6F, -1F, 0F, 0F, -0.5F));
        PartDefinition p_wing_l = root.addOrReplaceChild("wing_l",
                CubeListBuilder.create()
                        .texOffs(12, 0).addBox(0F, -9F, 0F, 11, 14, 1),
                PartPose.offsetAndRotation(3F, 10F, 2F, 0F, -0.25F, -0.15F));
        PartDefinition p_wingtip_l = p_wing_l.addOrReplaceChild("wingtip_l",
                CubeListBuilder.create()
                        .texOffs(82, 0).addBox(0F, -8F, 0F, 9, 13, 1),
                PartPose.offsetAndRotation(11F, -4F, 0F, 0F, -0.2F, -0.1F));
        PartDefinition p_wing_r = root.addOrReplaceChild("wing_r",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(-11F, -9F, 0F, 11, 14, 1),
                PartPose.offsetAndRotation(-3F, 10F, 2F, 0F, 0.25F, 0.15F));
        PartDefinition p_wingtip_r = p_wing_r.addOrReplaceChild("wingtip_r",
                CubeListBuilder.create()
                        .texOffs(102, 0).addBox(-9F, -8F, 0F, 9, 13, 1),
                PartPose.offsetAndRotation(-11F, -4F, 0F, 0F, 0.2F, 0.1F));
        PartDefinition p_hind_l = root.addOrReplaceChild("hind_l",
                CubeListBuilder.create()
                        .texOffs(148, 0).addBox(0F, -2F, 0F, 10, 11, 1),
                PartPose.offsetAndRotation(2F, 16F, 2F, 0F, -0.3F, 0.4F));
        PartDefinition p_hind_r = root.addOrReplaceChild("hind_r",
                CubeListBuilder.create()
                        .texOffs(170, 0).addBox(-10F, -2F, 0F, 10, 11, 1),
                PartPose.offsetAndRotation(-2F, 16F, 2F, 0F, 0.3F, -0.4F));
        PartDefinition p_arm_l = root.addOrReplaceChild("arm_l",
                CubeListBuilder.create()
                        .texOffs(94, 16).addBox(-0.5F, 0F, -0.5F, 1, 6, 1),
                PartPose.offsetAndRotation(3F, 12F, -2F, -0.6F, 0F, -0.3F));
        PartDefinition p_arm_r = root.addOrReplaceChild("arm_r",
                CubeListBuilder.create()
                        .texOffs(98, 16).addBox(-0.5F, 0F, -0.5F, 1, 6, 1),
                PartPose.offsetAndRotation(-3F, 12F, -2F, -0.6F, 0F, 0.3F));
        PartDefinition p_tail_l = root.addOrReplaceChild("tail_l",
                CubeListBuilder.create()
                        .texOffs(234, 0).addBox(-0.5F, 0F, -0.5F, 1, 9, 1),
                PartPose.offsetAndRotation(1.5F, 23F, 0F, 0.25F, 0F, -0.15F));
        PartDefinition p_tail_r = root.addOrReplaceChild("tail_r",
                CubeListBuilder.create()
                        .texOffs(238, 0).addBox(-0.5F, 0F, -0.5F, 1, 9, 1),
                PartPose.offsetAndRotation(-1.5F, 23F, 0F, 0.25F, 0F, 0.15F));
        PartDefinition p_e_crown = p_head.addOrReplaceChild("e_crown",
                CubeListBuilder.create()
                        .texOffs(178, 16).addBox(-6F, -1F, -0.5F, 12, 1, 1)
                        .texOffs(102, 16).addBox(-6F, -7F, -0.5F, 1, 6, 1)
                        .texOffs(106, 16).addBox(5F, -7F, -0.5F, 1, 6, 1)
                        .texOffs(242, 0).addBox(-0.5F, -10F, -0.5F, 1, 9, 1)
                        .texOffs(120, 16).addBox(-1.5F, -13F, -1F, 3, 3, 2),
                PartPose.offsetAndRotation(0F, -6F, 0F, 0F, 0F, 0F));
        PartDefinition p_e_wing_l = root.addOrReplaceChild("e_wing_l",
                CubeListBuilder.create()
                        .texOffs(16, 16).addBox(0F, -14F, 0F, 15, 8, 1),
                PartPose.offsetAndRotation(3F, 6F, 3F, 0F, -0.35F, -0.5F));
        PartDefinition p_e_wing_r = root.addOrReplaceChild("e_wing_r",
                CubeListBuilder.create()
                        .texOffs(48, 16).addBox(-15F, -14F, 0F, 15, 8, 1),
                PartPose.offsetAndRotation(-3F, 6F, 3F, 0F, 0.35F, 0.5F));
        PartDefinition p_e_lantern = p_body.addOrReplaceChild("e_lantern",
                CubeListBuilder.create()
                        .texOffs(80, 16).addBox(-2F, 0F, -2F, 4, 5, 3)
                        .texOffs(130, 16).addBox(-1F, 1F, -2.5F, 2, 3, 1),
                PartPose.offsetAndRotation(0F, 6F, -3F, 0F, 0F, 0F));
        PartDefinition p_e_ribbon_l = root.addOrReplaceChild("e_ribbon_l",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-0.5F, 0F, -0.5F, 1, 14, 2),
                PartPose.offsetAndRotation(4F, 14F, 1F, 0.15F, 0F, -0.35F));
        PartDefinition p_e_ribbon_r = root.addOrReplaceChild("e_ribbon_r",
                CubeListBuilder.create()
                        .texOffs(6, 0).addBox(-0.5F, 0F, -0.5F, 1, 14, 2),
                PartPose.offsetAndRotation(-4F, 14F, 1F, 0.15F, 0F, 0.35F));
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
        e_wing_l.visible = mob.isElder();
        e_wing_r.visible = mob.isElder();
        e_lantern.visible = mob.isElder();
        e_ribbon_l.visible = mob.isElder();
        e_ribbon_r.visible = mob.isElder();
        int move = mob.getMove();
        float t = mob.moveTime(age);
        boolean stunned = move == Beast.STUNNED;
        float speed = move > 0 ? 0.9F : 0.25F + mob.meter() * 0.004F;
        float flap = stunned ? 0.1F : Mth.sin(age * speed) * (move > 0 ? 0.65F : 0.3F);
        float spread = 0;
        if (move == Beast.ALERTED) {
            spread = Math.min(1.0F, t / 8.0F);
            flap = Mth.sin(t * 1.8F) * 0.18F;
            head.zRot = Mth.sin(t * 1.5F) * 0.15F;
        }
        wing_l.yRot += flap;
        wing_r.yRot -= flap;
        wingtip_l.yRot += Mth.sin(age * speed - 0.8F) * 0.35F;
        wingtip_r.yRot -= Mth.sin(age * speed - 0.8F) * 0.35F;
        wing_l.zRot -= spread * 0.45F;
        wing_r.zRot += spread * 0.45F;
        hind_l.yRot += flap * 0.7F;
        hind_r.yRot -= flap * 0.7F;
        e_wing_l.yRot += flap * 0.8F;
        e_wing_r.yRot -= flap * 0.8F;
        ant_l.xRot += Mth.sin(age * 0.2F) * 0.15F - spread * 0.5F;
        ant_r.xRot += Mth.cos(age * 0.2F) * 0.15F - spread * 0.5F;
        tail_l.xRot += Mth.sin(age * 0.15F) * 0.2F;
        tail_r.xRot += Mth.sin(age * 0.15F + 1) * 0.2F;
        e_ribbon_l.zRot += Mth.sin(age * 0.12F) * 0.15F;
        e_ribbon_r.zRot -= Mth.sin(age * 0.12F + 1) * 0.15F;
        e_lantern.zRot = Mth.sin(age * 0.1F) * 0.2F;
        if (move == 1) {
            body.xRot = t < 18 ? -0.3F : 0.9F;
            wing_l.yRot += t < 18 ? 0 : 0.9F;
            wing_r.yRot -= t < 18 ? 0 : 0.9F;
        } else if (move == 2) {
            arm_l.xRot = -1.8F + Mth.sin(t * 0.8F) * 0.4F;
            arm_r.xRot = arm_l.xRot;
        } else if (stunned) {
            body.xRot = 0.8F;
            head.xRot = 0.5F;
        }
    }
}
