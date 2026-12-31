package io.github.patiurco.apagavelas.client;

import io.github.patiurco.apagavelas.ApagavelasMod;
import io.github.patiurco.apagavelas.beast.Beast;
import io.github.patiurco.apagavelas.beast.Worm;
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
public class WormModel extends HierarchicalModel<Worm> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(ApagavelasMod.MODID, "worm"), "main");

    private final ModelPart root;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart jaw_n;
    private final ModelPart jaw_s;
    private final ModelPart jaw_w;
    private final ModelPart jaw_e;
    private final ModelPart seg1;
    private final ModelPart seg2;
    private final ModelPart seg3;
    private final ModelPart e_horn_l;
    private final ModelPart e_horn_r;
    private final ModelPart e_halo;
    private final ModelPart e_fin1;
    private final ModelPart e_fin2;

    public WormModel(ModelPart root) {
        this.root = root;
        this.neck = root.getChild("neck");
        this.head = root.getChild("neck").getChild("head");
        this.jaw_n = root.getChild("neck").getChild("head").getChild("jaw_n");
        this.jaw_s = root.getChild("neck").getChild("head").getChild("jaw_s");
        this.jaw_w = root.getChild("neck").getChild("head").getChild("jaw_w");
        this.jaw_e = root.getChild("neck").getChild("head").getChild("jaw_e");
        this.seg1 = root.getChild("seg1");
        this.seg2 = root.getChild("seg2");
        this.seg3 = root.getChild("seg3");
        this.e_horn_l = root.getChild("neck").getChild("head").getChild("e_horn_l");
        this.e_horn_r = root.getChild("neck").getChild("head").getChild("e_horn_r");
        this.e_halo = root.getChild("neck").getChild("head").getChild("e_halo");
        this.e_fin1 = root.getChild("neck").getChild("e_fin1");
        this.e_fin2 = root.getChild("seg1").getChild("e_fin2");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_neck = root.addOrReplaceChild("neck",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5F, -10F, -5F, 10, 12, 10),
                PartPose.offsetAndRotation(0F, 18F, 0F, 0F, 0F, 0F));
        PartDefinition p_head = p_neck.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(40, 0).addBox(-6F, -9F, -6F, 12, 9, 12)
                        .texOffs(36, 36).addBox(-4F, -10F, -4F, 8, 1, 8)
                        .texOffs(114, 36).addBox(-2F, -7F, -6.5F, 1, 2, 1)
                        .texOffs(118, 36).addBox(1F, -7F, -6.5F, 1, 2, 1),
                PartPose.offsetAndRotation(0F, -10F, 0F, 0F, 0F, 0F));
        PartDefinition p_jaw_n = p_head.addOrReplaceChild("jaw_n",
                CubeListBuilder.create()
                        .texOffs(82, 22).addBox(-2F, -8F, -1F, 4, 8, 2),
                PartPose.offsetAndRotation(0F, -9F, -5F, 0.5F, 0F, 0F));
        PartDefinition p_jaw_s = p_head.addOrReplaceChild("jaw_s",
                CubeListBuilder.create()
                        .texOffs(94, 22).addBox(-2F, -8F, -1F, 4, 8, 2),
                PartPose.offsetAndRotation(0F, -9F, 5F, -0.5F, 0F, 0F));
        PartDefinition p_jaw_w = p_head.addOrReplaceChild("jaw_w",
                CubeListBuilder.create()
                        .texOffs(42, 22).addBox(-1F, -8F, -2F, 2, 8, 4),
                PartPose.offsetAndRotation(-5F, -9F, 0F, 0F, 0F, -0.5F));
        PartDefinition p_jaw_e = p_head.addOrReplaceChild("jaw_e",
                CubeListBuilder.create()
                        .texOffs(54, 22).addBox(-1F, -8F, -2F, 2, 8, 4),
                PartPose.offsetAndRotation(5F, -9F, 0F, 0F, 0F, 0.5F));
        PartDefinition p_seg1 = root.addOrReplaceChild("seg1",
                CubeListBuilder.create()
                        .texOffs(88, 0).addBox(-4.5F, -4F, -3F, 9, 8, 8)
                        .texOffs(98, 36).addBox(-1F, -6F, -1F, 2, 2, 2),
                PartPose.offsetAndRotation(0F, 20F, 7F, 0F, 0F, 0F));
        PartDefinition p_seg2 = root.addOrReplaceChild("seg2",
                CubeListBuilder.create()
                        .texOffs(12, 22).addBox(-4F, -3F, -3F, 8, 6, 7)
                        .texOffs(106, 36).addBox(-1F, -5F, -1F, 2, 2, 2),
                PartPose.offsetAndRotation(0F, 21F, 14F, 0F, 0F, 0F));
        PartDefinition p_seg3 = root.addOrReplaceChild("seg3",
                CubeListBuilder.create()
                        .texOffs(0, 36).addBox(-3F, -2F, -3F, 6, 4, 6),
                PartPose.offsetAndRotation(0F, 22F, 20F, 0F, 0F, 0F));
        PartDefinition p_e_horn_l = p_head.addOrReplaceChild("e_horn_l",
                CubeListBuilder.create()
                        .texOffs(66, 22).addBox(0F, -10F, -1F, 2, 10, 2)
                        .texOffs(82, 36).addBox(1F, -14F, -1F, 2, 5, 2),
                PartPose.offsetAndRotation(5F, -8F, 0F, 0F, 0F, 0.4F));
        PartDefinition p_e_horn_r = p_head.addOrReplaceChild("e_horn_r",
                CubeListBuilder.create()
                        .texOffs(74, 22).addBox(-2F, -10F, -1F, 2, 10, 2)
                        .texOffs(90, 36).addBox(-3F, -14F, -1F, 2, 5, 2),
                PartPose.offsetAndRotation(-5F, -8F, 0F, 0F, 0F, -0.4F));
        PartDefinition p_e_halo = p_head.addOrReplaceChild("e_halo",
                CubeListBuilder.create()
                        .texOffs(0, 46).addBox(-7F, -1F, 0F, 14, 2, 1)
                        .texOffs(24, 36).addBox(-7F, -10F, 0F, 2, 9, 1)
                        .texOffs(30, 36).addBox(5F, -10F, 0F, 2, 9, 1)
                        .texOffs(30, 46).addBox(-5F, -12F, 0F, 10, 2, 1),
                PartPose.offsetAndRotation(0F, -18F, 3F, 0F, 0F, 0F));
        PartDefinition p_e_fin1 = p_neck.addOrReplaceChild("e_fin1",
                CubeListBuilder.create()
                        .texOffs(0, 22).addBox(-1F, -4F, 0F, 2, 10, 4),
                PartPose.offsetAndRotation(0F, -4F, 5F, 0F, 0F, 0F));
        PartDefinition p_e_fin2 = p_seg1.addOrReplaceChild("e_fin2",
                CubeListBuilder.create()
                        .texOffs(68, 36).addBox(-1F, -6F, 0F, 2, 4, 5),
                PartPose.offsetAndRotation(0F, -4F, 0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(Worm mob, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        e_horn_l.visible = mob.isElder();
        e_horn_r.visible = mob.isElder();
        e_halo.visible = mob.isElder();
        e_fin1.visible = mob.isElder();
        e_fin2.visible = mob.isElder();
        boolean under = mob.isBurrowed();
        neck.visible = !under;
        seg1.visible = !under;
        seg2.visible = !under;
        seg3.visible = !under;
        float wave = age * 0.15F;
        neck.zRot += Mth.sin(wave) * 0.08F;
        seg1.x += Mth.sin(wave + 1) * 1.2F;
        seg2.x += Mth.sin(wave + 2) * 2.0F;
        seg3.x += Mth.sin(wave + 3) * 2.8F;
        float open = mob.getMove() > 1 ? 0.6F : Mth.sin(age * 0.1F) * 0.12F;
        jaw_n.xRot += open;
        jaw_s.xRot -= open;
        jaw_w.zRot -= open;
        jaw_e.zRot += open;
        if (mob.getMove() == 2 || mob.getMove() == 4) {
            neck.xRot -= 0.4F;
        }
        e_halo.zRot = age * 0.05F;
    }
}
