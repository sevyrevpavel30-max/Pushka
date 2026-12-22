package com.pasha.blackpowder.registry;

import com.pasha.blackpowder.BlackpowderMod;
import com.pasha.blackpowder.item.FieldCannonItem;
import com.pasha.blackpowder.item.FlintlockRifleItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BlackpowderMod.MOD_ID);

    public static final RegistryObject<Item> FLINTLOCK_RIFLE = ITEMS.register("flintlock_rifle",
            () -> new FlintlockRifleItem(new Item.Properties().stacksTo(1).durability(384)));

    public static final RegistryObject<Item> MUSKET_CARTRIDGE = ITEMS.register("musket_cartridge",
            () -> new Item(new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> CANNONBALL = ITEMS.register("cannonball",
            () -> new Item(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> GRAPESHOT = ITEMS.register("grapeshot",
            () -> new Item(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> FIELD_CANNON = ITEMS.register("field_cannon",
            () -> new FieldCannonItem(new Item.Properties().stacksTo(1)));
}
