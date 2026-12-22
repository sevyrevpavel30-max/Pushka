package com.pasha.blackpowder.event;

import com.pasha.blackpowder.BlackpowderMod;
import com.pasha.blackpowder.entity.FieldCannonEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BlackpowderMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CommonForgeEvents {

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        Player player = event.getEntity();
        ItemStack held = event.getItemStack();
        if (!player.isShiftKeyDown() || !held.is(Items.LEAD)) {
            return;
        }
        if (event.getTarget() instanceof LivingEntity target && !(target instanceof Player)) {
            if (!player.level().isClientSide) {
                CompoundTag tag = held.getOrCreateTag();
                tag.putUUID(FieldCannonEntity.LEAD_TOW_UUID_TAG, target.getUUID());
                tag.putString(FieldCannonEntity.LEAD_TOW_NAME_TAG, target.getDisplayName().getString());
                player.level().playSound(null, target.getX(), target.getY(), target.getZ(),
                        SoundEvents.LEASH_KNOT_PLACE, SoundSource.PLAYERS, 0.8F, 1.2F);
                player.displayClientMessage(
                        Component.translatable("message.blackpowder.tow_mount_selected", target.getDisplayName())
                                .withStyle(ChatFormatting.GOLD), true);
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(player.level().isClientSide));
        }
    }
}
