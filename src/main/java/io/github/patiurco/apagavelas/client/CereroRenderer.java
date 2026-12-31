package io.github.patiurco.apagavelas.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.patiurco.apagavelas.Apagavelas;
import io.github.patiurco.apagavelas.ApagavelasMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class CereroRenderer extends ApagavelasRenderer {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ApagavelasMod.MODID, "textures/entity/cerero.png");

    public CereroRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.6F;
    }

    @Override
    public ResourceLocation getTextureLocation(Apagavelas mob) {
        return TEXTURE;
    }

    @Override
    protected void scale(Apagavelas mob, PoseStack pose, float partialTick) {
        pose.scale(1.35F, 1.35F, 1.35F);
    }
}
