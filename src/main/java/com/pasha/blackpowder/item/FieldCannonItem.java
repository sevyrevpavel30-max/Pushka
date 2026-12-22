package com.pasha.blackpowder.item;

import com.pasha.blackpowder.entity.FieldCannonEntity;
import com.pasha.blackpowder.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FieldCannonItem extends Item {
    public FieldCannonItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide) {
            Vec3 pos = context.getClickLocation();
            Player player = context.getPlayer();
            FieldCannonEntity cannon = new FieldCannonEntity(ModEntities.FIELD_CANNON.get(), level);
            cannon.setPos(pos.x, pos.y + 0.05, pos.z);
            if (player != null) {
                cannon.setYRot(player.getYRot());
                cannon.yRotO = player.getYRot();
            }
            level.addFreshEntity(cannon);
            level.playSound(null, pos.x, pos.y, pos.z,
                    SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.0F, 0.75F);

            if (player == null || !player.getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.blackpowder.cannon.load").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.blackpowder.cannon.fire").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.blackpowder.cannon.tow").withStyle(ChatFormatting.GOLD));
    }
}
