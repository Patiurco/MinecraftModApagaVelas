package io.github.patiurco.torreonhelado;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Báculo de hielo: dispara bolas que crecen. Necesita bolas de hielo como munición. */
public class IceStaffItem extends Item {
    public static final int COOLDOWN = 25;

    public IceStaffItem(Properties properties) {
        super(properties);
    }

    private static ItemStack ammo(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(TorreonMod.ICE_BALL_ITEM.get())) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack staff = player.getItemInHand(hand);
        ItemStack balls = ammo(player);
        if (balls.isEmpty() && !player.getAbilities().instabuild) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.torreonhelado.no_ammo"), true);
            }
            return InteractionResultHolder.fail(staff);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 1.5F);
        if (!level.isClientSide) {
            IceBall ball = new IceBall(level, player, true);
            ball.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, 2.2F, 0.3F);
            level.addFreshEntity(ball);
            balls.consume(1, player);
            staff.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        }
        player.getCooldowns().addCooldown(this, COOLDOWN);
        return InteractionResultHolder.sidedSuccess(staff, level.isClientSide);
    }
}
