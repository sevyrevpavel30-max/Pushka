package com.pasha.blackpowder.item;

import com.pasha.blackpowder.client.RifleClientExtensions;
import com.pasha.blackpowder.config.BlackpowderConfig;
import com.pasha.blackpowder.entity.MusketBallEntity;
import com.pasha.blackpowder.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class FlintlockRifleItem extends Item {
    private static final String TAG_LOADED = "Loaded";

    public FlintlockRifleItem(Properties properties) {
        super(properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(RifleClientExtensions.INSTANCE);
    }

    public static boolean isLoaded(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(TAG_LOADED);
    }

    public static void setLoaded(ItemStack stack, boolean loaded) {
        stack.getOrCreateTag().putBoolean(TAG_LOADED, loaded);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        // Use NONE so vanilla bow/crossbow pose does not override our custom rifle animations
        return UseAnim.NONE;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (isLoaded(stack)) {
            fire(level, player, hand, stack);
            return InteractionResultHolder.consume(stack);
        }

        if (player.getAbilities().instabuild || !findAmmo(player).isEmpty()) {
            player.startUsingItem(hand);
            if (!level.isClientSide) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.CROSSBOW_LOADING_START, SoundSource.PLAYERS, 0.8F, 0.9F);
            }
            return InteractionResultHolder.consume(stack);
        }

        if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable("message.blackpowder.no_cartridge")
                    .withStyle(ChatFormatting.RED), true);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.7F, 1.4F);
        }
        return InteractionResultHolder.fail(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseTicks) {
        if (!(entity instanceof Player player) || isLoaded(stack)) {
            return;
        }
        int reloadTicks = BlackpowderConfig.RIFLE_RELOAD_TICKS.get();
        int elapsed = getUseDuration(stack) - remainingUseTicks;

        if (!level.isClientSide) {
            if (elapsed == reloadTicks / 3) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.SAND_PLACE, SoundSource.PLAYERS, 0.65F, 1.25F);
            } else if (elapsed == (reloadTicks * 2) / 3) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.WOOD_HIT, SoundSource.PLAYERS, 0.75F, 1.45F);
            } else if (elapsed >= reloadTicks) {
                ItemStack ammo = findAmmo(player);
                if (player.getAbilities().instabuild || !ammo.isEmpty()) {
                    if (!player.getAbilities().instabuild) {
                        ammo.shrink(1);
                    }
                    setLoaded(stack, true);
                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 1.0F, 1.35F);
                    player.displayClientMessage(Component.translatable("message.blackpowder.rifle_loaded")
                            .withStyle(ChatFormatting.GREEN), true);
                    player.stopUsingItem();
                }
            }
        }
    }

    private void fire(Level level, Player player, InteractionHand hand, ItemStack stack) {
        if (!level.isClientSide) {
            MusketBallEntity bullet = new MusketBallEntity(level, player);
            bullet.setDamage(BlackpowderConfig.RIFLE_DAMAGE.get().floatValue());
            float inaccuracy = player.isCrouching() ? 0.25F : 0.75F;
            bullet.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 4.4F, inaccuracy);
            level.addFreshEntity(bullet);

            setLoaded(stack, false);
            if (!player.getAbilities().instabuild) {
                stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            }

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.PLAYERS, 1.4F, 0.82F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.65F, 1.55F);

            if (level instanceof ServerLevel serverLevel) {
                Vec3 look = player.getLookAngle();
                Vec3 muzzle = player.getEyePosition().add(look.scale(1.25));
                serverLevel.sendParticles(ParticleTypes.FLAME, muzzle.x, muzzle.y, muzzle.z,
                        6, 0.05, 0.05, 0.05, 0.05);
                serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, muzzle.x, muzzle.y, muzzle.z,
                        10, 0.12, 0.12, 0.12, 0.03);
                serverLevel.sendParticles(ParticleTypes.CLOUD, muzzle.x, muzzle.y, muzzle.z,
                        4, 0.08, 0.08, 0.08, 0.04);
            }
        } else {
            player.setXRot(Math.max(-90.0F, player.getXRot() - 3.2F));
        }

        player.getCooldowns().addCooldown(this, 10);
    }

    private ItemStack findAmmo(Player player) {
        if (player.getOffhandItem().is(ModItems.MUSKET_CARTRIDGE.get())) {
            return player.getOffhandItem();
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack candidate = player.getInventory().getItem(i);
            if (candidate.is(ModItems.MUSKET_CARTRIDGE.get())) {
                return candidate;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(Items.IRON_INGOT);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (isLoaded(stack)) {
            tooltip.add(Component.translatable("tooltip.blackpowder.rifle.loaded").withStyle(ChatFormatting.GREEN));
        } else {
            tooltip.add(Component.translatable("tooltip.blackpowder.rifle.unloaded").withStyle(ChatFormatting.GRAY));
        }
    }
}
