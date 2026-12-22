package com.pasha.blackpowder.registry;

import com.pasha.blackpowder.BlackpowderMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BlackpowderMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> BLACKPOWDER_TAB = CREATIVE_TABS.register("blackpowder_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.blackpowder"))
                    .icon(() -> new ItemStack(ModItems.FLINTLOCK_RIFLE.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.FLINTLOCK_RIFLE.get());
                        output.accept(ModItems.MUSKET_CARTRIDGE.get());
                        output.accept(ModItems.FIELD_CANNON.get());
                        output.accept(ModItems.CANNONBALL.get());
                        output.accept(ModItems.GRAPESHOT.get());
                    })
                    .build());
}
