package io.github.patiurco.apagavelas.dodge;

import java.util.HashMap;
import java.util.Map;

import io.github.patiurco.apagavelas.beast.Worm;
import io.github.patiurco.apagavelas.fx.Fx;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Esquiva: medio segundo sin recibir golpes de criaturas, con enfriamiento. */
public final class Dodge {
    public static final int WINDOW = 10;
    public static final int COOLDOWN = 25;
    public static final int ROLL = 11;

    public record Request(float x, float z) implements CustomPacketPayload {
        public static final Type<Request> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath("apagavelas", "esquivar"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Request> CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT, Request::x, ByteBufCodecs.FLOAT, Request::z, Request::new);

        @Override
        public Type<Request> type() {
            return TYPE;
        }
    }

    public record Rolled(int entity, float x, float z) implements CustomPacketPayload {
        public static final Type<Rolled> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath("apagavelas", "rodando"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Rolled> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Rolled::entity, ByteBufCodecs.FLOAT, Rolled::x,
                ByteBufCodecs.FLOAT, Rolled::z, Rolled::new);

        @Override
        public Type<Rolled> type() {
            return TYPE;
        }
    }

    /** Giros en curso que el cliente está dibujando. */
    public record Roll(long start, float x, float z) {
    }

    public static final Map<Integer, Roll> ROLLS = new HashMap<>();

    private Dodge() {
    }

    public static void register(IEventBus bus) {
        bus.addListener(Dodge::payloads);
        NeoForge.EVENT_BUS.addListener(Dodge::protect);
    }

    private static void payloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(Request.TYPE, Request.CODEC, (p, ctx) -> perform(ctx.player(), p.x(), p.z()));
        registrar.playToClient(Rolled.TYPE, Rolled.CODEC, (p, ctx) ->
                ROLLS.put(p.entity(), new Roll(ctx.player().level().getGameTime(), p.x(), p.z())));
    }

    private static void perform(Player player, float x, float z) {
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }
        // Dentro del gusano, la tecla sirve para forcejear.
        if (player.getVehicle() instanceof Worm worm) {
            worm.struggle(player, 2.0F);
            return;
        }
        long now = player.level().getGameTime();
        if (now < player.getPersistentData().getLong("apaga_dodge_cd")) {
            return;
        }
        player.getPersistentData().putLong("apaga_dodge_cd",
                now + (player.hasEffect(Fx.GRIEF) ? COOLDOWN * 2 : COOLDOWN) - 3);
        grant(player);
        player.causeFoodExhaustion(0.5F);
        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP,
                SoundSource.PLAYERS, 0.6F, 1.6F);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new Rolled(player.getId(), x, z));
    }

    public static void grant(LivingEntity entity) {
        entity.getPersistentData().putLong("apaga_dodge_until", entity.level().getGameTime() + WINDOW);
    }

    public static boolean isDodging(LivingEntity entity) {
        return entity.level().getGameTime() < entity.getPersistentData().getLong("apaga_dodge_until");
    }

    private static void protect(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() != null && isDodging(event.getEntity())) {
            event.setCanceled(true);
        }
    }
}
