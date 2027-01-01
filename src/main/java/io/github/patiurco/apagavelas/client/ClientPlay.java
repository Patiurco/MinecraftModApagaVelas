package io.github.patiurco.apagavelas.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.math.Axis;
import io.github.patiurco.apagavelas.ApagavelasMod;
import io.github.patiurco.apagavelas.beast.Worm;
import io.github.patiurco.apagavelas.dodge.Dodge;
import io.github.patiurco.apagavelas.fx.Fx;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** Tecla de esquiva, animación de rodada, pantallas de efectos. */
@EventBusSubscriber(modid = ApagavelasMod.MODID, value = Dist.CLIENT)
public class ClientPlay {
    public static final KeyMapping DODGE = new KeyMapping("key.apagavelas.dodge", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R, "key.categories.movement");

    private static long readyAt;
    private static int pushed = -1;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            Dodge.ROLLS.clear();
            readyAt = 0;
            return;
        }
        while (DODGE.consumeClick()) {
            if (mc.screen != null) {
                continue;
            }
            if (player.getVehicle() instanceof Worm) {
                PacketDistributor.sendToServer(new Dodge.Request(0, 0));
                continue;
            }
            long now = player.level().getGameTime();
            if (now < readyAt || !player.onGround() || player.isPassenger() || player.isSpectator()) {
                continue;
            }
            readyAt = now + (player.hasEffect(Fx.GRIEF) ? Dodge.COOLDOWN * 2 : Dodge.COOLDOWN);
            // Rueda hacia donde te mueves; quieto, hacia atrás.
            float side = player.input.leftImpulse;
            float ahead = player.input.forwardImpulse;
            if (side == 0 && ahead == 0) {
                ahead = -1;
            }
            Vec3 dir = new Vec3(side, 0, ahead).normalize().yRot(-player.getYRot() * Mth.DEG_TO_RAD);
            player.setDeltaMovement(dir.x * 0.95, 0.22, dir.z * 0.95);
            PacketDistributor.sendToServer(new Dodge.Request((float) dir.x, (float) dir.z));
        }
    }

    private static float progress(Player player, float partialTick) {
        Dodge.Roll roll = Dodge.ROLLS.get(player.getId());
        if (roll == null) {
            return -1;
        }
        float p = (player.level().getGameTime() - roll.start() + partialTick) / Dodge.ROLL;
        return p >= 0 && p < 1 ? p : -1;
    }

    @SubscribeEvent
    public static void rollStart(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        float p = progress(player, event.getPartialTick());
        if (p < 0 || player.getVehicle() instanceof Worm) {
            return;
        }
        Dodge.Roll roll = Dodge.ROLLS.get(player.getId());
        var pose = event.getPoseStack();
        pose.pushPose();
        pushed = player.getId();
        float tuck = 1.0F - Mth.sin(p * Mth.PI) * 0.3F;
        pose.translate(0, 0.9 * tuck, 0);
        float eased = p * p * (3 - 2 * p);
        pose.mulPose(Axis.of(new org.joml.Vector3f(roll.z(), 0, -roll.x()).normalize()).rotationDegrees(eased * 360));
        pose.scale(1, tuck, 1);
        pose.translate(0, -0.9, 0);
    }

    @SubscribeEvent
    public static void rollEnd(RenderPlayerEvent.Post event) {
        if (pushed == event.getEntity().getId()) {
            event.getPoseStack().popPose();
            pushed = -1;
        }
    }

    /** Quien está dentro del gusano no se ve. */
    @SubscribeEvent
    public static void hideSwallowed(RenderLivingEvent.Pre<?, ?> event) {
        if (event.getEntity().getVehicle() instanceof Worm) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void camera(ViewportEvent.ComputeCameraAngles event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        float p = progress(player, (float) event.getPartialTick());
        if (p >= 0) {
            Dodge.Roll roll = Dodge.ROLLS.get(player.getId());
            Vec3 local = new Vec3(roll.x(), 0, roll.z()).yRot(player.getYRot() * Mth.DEG_TO_RAD);
            float wave = Mth.sin(p * Mth.PI);
            event.setRoll(event.getRoll() - (float) local.x * wave * 14);
            event.setPitch(event.getPitch() + (float) local.z * wave * 12);
        }
    }

    public static void hud(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.options.hideGui) {
            return;
        }
        int w = graphics.guiWidth();
        int h = graphics.guiHeight();
        float pulse = 0.8F + Mth.sin((player.tickCount + delta.getGameTimeDeltaPartialTick(false)) * 0.2F) * 0.2F;
        if (player.hasEffect(Fx.SILT)) {
            veil(graphics, w, h, 0xC9A45C, (int) (210 * pulse), h / 2);
        }
        if (player.hasEffect(Fx.GRIEF)) {
            veil(graphics, w, h, 0x2A0C48, (int) (190 * pulse), h / 3);
        }
        if (player.getVehicle() instanceof Worm) {
            veil(graphics, w, h, 0x3A0610, 250, h / 2);
            graphics.drawCenteredString(mc.font, Component.translatable("hud.apagavelas.swallowed",
                    DODGE.getTranslatedKeyMessage()), w / 2, h / 2 + 24, 0xFFFFFF);
        }
        long left = readyAt - player.level().getGameTime();
        if (left > 0) {
            int width = (int) (20 * Math.max(0, 1 - left / (float) Dodge.COOLDOWN));
            graphics.fill(w / 2 - 10, h / 2 + 10, w / 2 + 10, h / 2 + 12, 0x80000000);
            graphics.fill(w / 2 - 10, h / 2 + 10, w / 2 - 10 + width, h / 2 + 12, 0xFFFFFFFF);
        }
    }

    private static void veil(GuiGraphics graphics, int w, int h, int rgb, int alpha, int depth) {
        int solid = Mth.clamp(alpha, 0, 255) << 24 | rgb;
        graphics.fillGradient(0, 0, w, depth, solid, rgb);
        graphics.fillGradient(0, h - depth, w, h, rgb, solid);
    }
}
