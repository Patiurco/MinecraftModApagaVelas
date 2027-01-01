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
public class WormModel<T extends Worm> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(ApagavelasMod.MODID, "worm"), "main");

    private final ModelPart root;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart jaw_n;
    private final ModelPart jaw_s;
    private final ModelPart jaw_w;
    private final ModelPart jaw_e;
    private final ModelPart e_horn_l;
    private final ModelPart e_horn_r;
    private final ModelPart e_halo;
    private final ModelPart seg1;
    private final ModelPart e_fin1;
    private final ModelPart seg2;
    private final ModelPart seg3;
    private final ModelPart e_fin3;
    private final ModelPart seg4;
    private final ModelPart seg5;
    private final ModelPart e_fin5;
    private final ModelPart seg6;
    private final ModelPart seg7;
    private final ModelPart e_fin7;
    private final ModelPart seg8;
    private final ModelPart seg9;
    private final ModelPart seg10;

    public WormModel(ModelPart root) {
        this.root = root;
        this.neck = root.getChild("neck");
        this.head = root.getChild("neck").getChild("head");
        this.jaw_n = root.getChild("neck").getChild("head").getChild("jaw_n");
        this.jaw_s = root.getChild("neck").getChild("head").getChild("jaw_s");
        this.jaw_w = root.getChild("neck").getChild("head").getChild("jaw_w");
        this.jaw_e = root.getChild("neck").getChild("head").getChild("jaw_e");
        this.e_horn_l = root.getChild("neck").getChild("head").getChild("e_horn_l");
        this.e_horn_r = root.getChild("neck").getChild("head").getChild("e_horn_r");
        this.e_halo = root.getChild("neck").getChild("head").getChild("e_halo");
        this.seg1 = root.getChild("seg1");
        this.e_fin1 = root.getChild("seg1").getChild("e_fin1");
        this.seg2 = root.getChild("seg2");
        this.seg3 = root.getChild("seg3");
        this.e_fin3 = root.getChild("seg3").getChild("e_fin3");
        this.seg4 = root.getChild("seg4");
        this.seg5 = root.getChild("seg5");
        this.e_fin5 = root.getChild("seg5").getChild("e_fin5");
        this.seg6 = root.getChild("seg6");
        this.seg7 = root.getChild("seg7");
        this.e_fin7 = root.getChild("seg7").getChild("e_fin7");
        this.seg8 = root.getChild("seg8");
        this.seg9 = root.getChild("seg9");
        this.seg10 = root.getChild("seg10");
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
                        .texOffs(0, 34).addBox(-4F, -10F, -4F, 8, 1, 8)
                        .texOffs(88, 34).addBox(-2F, -7F, -6.5F, 1, 2, 1)
                        .texOffs(92, 34).addBox(1F, -7F, -6.5F, 1, 2, 1),
                PartPose.offsetAndRotation(0F, -10F, 0F, 0F, 0F, 0F));
        PartDefinition p_jaw_n = p_head.addOrReplaceChild("jaw_n",
                CubeListBuilder.create()
                        .texOffs(174, 22).addBox(-2F, -8F, -1F, 4, 8, 2),
                PartPose.offsetAndRotation(0F, -9F, -5F, 0.5F, 0F, 0F));
        PartDefinition p_jaw_s = p_head.addOrReplaceChild("jaw_s",
                CubeListBuilder.create()
                        .texOffs(186, 22).addBox(-2F, -8F, -1F, 4, 8, 2),
                PartPose.offsetAndRotation(0F, -9F, 5F, -0.5F, 0F, 0F));
        PartDefinition p_jaw_w = p_head.addOrReplaceChild("jaw_w",
                CubeListBuilder.create()
                        .texOffs(238, 0).addBox(-1F, -8F, -2F, 2, 8, 4),
                PartPose.offsetAndRotation(-5F, -9F, 0F, 0F, 0F, -0.5F));
        PartDefinition p_jaw_e = p_head.addOrReplaceChild("jaw_e",
                CubeListBuilder.create()
                        .texOffs(0, 22).addBox(-1F, -8F, -2F, 2, 8, 4),
                PartPose.offsetAndRotation(5F, -9F, 0F, 0F, 0F, 0.5F));
        PartDefinition p_e_horn_l = p_head.addOrReplaceChild("e_horn_l",
                CubeListBuilder.create()
                        .texOffs(12, 22).addBox(0F, -10F, -1F, 2, 10, 2)
                        .texOffs(32, 34).addBox(1F, -14F, -1F, 2, 5, 2),
                PartPose.offsetAndRotation(5F, -8F, 0F, 0F, 0F, 0.4F));
        PartDefinition p_e_horn_r = p_head.addOrReplaceChild("e_horn_r",
                CubeListBuilder.create()
                        .texOffs(20, 22).addBox(-2F, -10F, -1F, 2, 10, 2)
                        .texOffs(40, 34).addBox(-3F, -14F, -1F, 2, 5, 2),
                PartPose.offsetAndRotation(-5F, -8F, 0F, 0F, 0F, -0.4F));
        PartDefinition p_e_halo = p_head.addOrReplaceChild("e_halo",
                CubeListBuilder.create()
                        .texOffs(96, 34).addBox(-7F, -1F, 0F, 14, 2, 1)
                        .texOffs(198, 22).addBox(-7F, -10F, 0F, 2, 9, 1)
                        .texOffs(204, 22).addBox(5F, -10F, 0F, 2, 9, 1)
                        .texOffs(126, 34).addBox(-5F, -12F, 0F, 10, 2, 1),
                PartPose.offsetAndRotation(0F, -18F, 3F, 0F, 0F, 0F));
        PartDefinition p_seg1 = root.addOrReplaceChild("seg1",
                CubeListBuilder.create()
                        .texOffs(88, 0).addBox(-4.5F, -4.0F, -3F, 9, 8, 7)
                        .texOffs(48, 34).addBox(-1F, -6.0F, -1F, 2, 2, 2),
                PartPose.offsetAndRotation(0F, 20.0F, 9.5F, 0F, 0F, 0F));
        PartDefinition p_e_fin1 = p_seg1.addOrReplaceChild("e_fin1",
                CubeListBuilder.create()
                        .texOffs(80, 22).addBox(-1F, -6.5F, -2F, 2, 7, 4),
                PartPose.offsetAndRotation(0F, -4.0F, 0F, 0F, 0F, 0F));
        PartDefinition p_seg2 = root.addOrReplaceChild("seg2",
                CubeListBuilder.create()
                        .texOffs(120, 0).addBox(-4.5F, -3.5F, -3F, 9, 7, 7),
                PartPose.offsetAndRotation(0F, 20.5F, 15.0F, 0F, 0F, 0F));
        PartDefinition p_seg3 = root.addOrReplaceChild("seg3",
                CubeListBuilder.create()
                        .texOffs(152, 0).addBox(-4.0F, -3.5F, -3F, 8, 7, 7)
                        .texOffs(56, 34).addBox(-1F, -5.5F, -1F, 2, 2, 2),
                PartPose.offsetAndRotation(0F, 20.5F, 20.5F, 0F, 0F, 0F));
        PartDefinition p_e_fin3 = p_seg3.addOrReplaceChild("e_fin3",
                CubeListBuilder.create()
                        .texOffs(92, 22).addBox(-1F, -5.5F, -2F, 2, 7, 4),
                PartPose.offsetAndRotation(0F, -3.5F, 0F, 0F, 0F, 0F));
        PartDefinition p_seg4 = root.addOrReplaceChild("seg4",
                CubeListBuilder.create()
                        .texOffs(182, 0).addBox(-3.5F, -3.0F, -3F, 7, 6, 7),
                PartPose.offsetAndRotation(0F, 21.0F, 26.0F, 0F, 0F, 0F));
        PartDefinition p_seg5 = root.addOrReplaceChild("seg5",
                CubeListBuilder.create()
                        .texOffs(210, 0).addBox(-3.5F, -3.0F, -3F, 7, 6, 7)
                        .texOffs(64, 34).addBox(-1F, -5.0F, -1F, 2, 2, 2),
                PartPose.offsetAndRotation(0F, 21.0F, 31.5F, 0F, 0F, 0F));
        PartDefinition p_e_fin5 = p_seg5.addOrReplaceChild("e_fin5",
                CubeListBuilder.create()
                        .texOffs(104, 22).addBox(-1F, -4.5F, -2F, 2, 7, 4),
                PartPose.offsetAndRotation(0F, -3.0F, 0F, 0F, 0F, 0F));
        PartDefinition p_seg6 = root.addOrReplaceChild("seg6",
                CubeListBuilder.create()
                        .texOffs(28, 22).addBox(-3.0F, -2.5F, -3F, 6, 5, 7),
                PartPose.offsetAndRotation(0F, 21.5F, 37.0F, 0F, 0F, 0F));
        PartDefinition p_seg7 = root.addOrReplaceChild("seg7",
                CubeListBuilder.create()
                        .texOffs(54, 22).addBox(-3.0F, -2.5F, -3F, 6, 5, 7)
                        .texOffs(72, 34).addBox(-1F, -4.5F, -1F, 2, 2, 2),
                PartPose.offsetAndRotation(0F, 21.5F, 42.5F, 0F, 0F, 0F));
        PartDefinition p_e_fin7 = p_seg7.addOrReplaceChild("e_fin7",
                CubeListBuilder.create()
                        .texOffs(116, 22).addBox(-1F, -3.5F, -2F, 2, 7, 4),
                PartPose.offsetAndRotation(0F, -2.5F, 0F, 0F, 0F, 0F));
        PartDefinition p_seg8 = root.addOrReplaceChild("seg8",
                CubeListBuilder.create()
                        .texOffs(128, 22).addBox(-2.5F, -2.0F, -3F, 5, 4, 7),
                PartPose.offsetAndRotation(0F, 22.0F, 48.0F, 0F, 0F, 0F));
        PartDefinition p_seg9 = root.addOrReplaceChild("seg9",
                CubeListBuilder.create()
                        .texOffs(152, 22).addBox(-2.0F, -2.0F, -3F, 4, 4, 7)
                        .texOffs(80, 34).addBox(-1F, -4.0F, -1F, 2, 2, 2),
                PartPose.offsetAndRotation(0F, 22.0F, 53.5F, 0F, 0F, 0F));
        PartDefinition p_seg10 = root.addOrReplaceChild("seg10",
                CubeListBuilder.create()
                        .texOffs(210, 22).addBox(-2.0F, -1.5F, -3F, 4, 3, 7),
                PartPose.offsetAndRotation(0F, 22.5F, 59.0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(T mob, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        e_horn_l.visible = mob.isElder();
        e_horn_r.visible = mob.isElder();
        e_halo.visible = mob.isElder();
        e_fin1.visible = mob.isElder();
        e_fin3.visible = mob.isElder();
        e_fin5.visible = mob.isElder();
        e_fin7.visible = mob.isElder();
        int move = mob.getMove();
        float t = mob.moveTime(age);
        boolean under = mob.isBurrowed();
        boolean stunned = move == Beast.STUNNED;
        neck.visible = !under;
        float wave = age * 0.18F;
        ModelPart[] tail = {seg1, seg2, seg3, seg4, seg5, seg6, seg7, seg8, seg9, seg10};
        float amp = stunned ? 0.3F : 1.0F + limbSwingAmount * 2.0F;
        for (int i = 0; i < tail.length; i++) {
            float phase = wave - i * 0.65F;
            tail[i].visible = !under;
            tail[i].x += Mth.sin(phase) * (1.2F + i * 0.45F) * amp;
            tail[i].yRot = Mth.cos(phase) * 0.28F * amp;
            tail[i].y -= Math.max(0, Mth.sin(phase * 1.3F)) * 1.2F;
        }
        neck.zRot = Mth.sin(wave) * 0.1F;
        neck.xRot = Mth.sin(wave * 0.7F) * 0.06F;
        float open = Mth.sin(age * 0.1F) * 0.12F;
        if (move == Beast.ALERTED) {
            float rise = Math.min(1.0F, t / 12.0F);
            neck.y -= 5 * rise;
            neck.yScale = 1.0F + 0.25F * rise;
            neck.zRot = Mth.sin(t * 0.9F) * 0.18F;
            open = 0.8F * rise;
        } else if (move == 2) {
            // Engullir: se yergue, abre del todo y se lanza.
            float wind = Math.min(1.0F, t / 24.0F);
            neck.xRot = t < 24 ? -0.6F * wind : t < 36 ? 0.9F : Mth.sin(t * 0.6F) * 0.12F;
            open = t < 34 ? 1.1F * wind : -0.45F;
            if (t > 36) {
                neck.xScale = 1.15F + Mth.sin(t * 0.5F) * 0.12F;
                neck.zScale = neck.xScale;
            }
        } else if (move > 2) {
            neck.xRot = -0.35F;
            open = 0.6F + Mth.sin(t) * 0.15F;
        } else if (stunned) {
            neck.xRot = 0.7F;
            open = 0.4F;
        }
        jaw_n.xRot += open;
        jaw_s.xRot -= open;
        jaw_w.zRot -= open;
        jaw_e.zRot += open;
        e_halo.zRot = age * 0.08F;
    }
}
