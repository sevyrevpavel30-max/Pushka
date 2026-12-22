package com.pasha.blackpowder.registry;

import com.pasha.blackpowder.BlackpowderMod;
import com.pasha.blackpowder.entity.CannonballEntity;
import com.pasha.blackpowder.entity.FieldCannonEntity;
import com.pasha.blackpowder.entity.MusketBallEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, BlackpowderMod.MOD_ID);

    public static final RegistryObject<EntityType<MusketBallEntity>> MUSKET_BALL = ENTITIES.register("musket_ball",
            () -> EntityType.Builder.<MusketBallEntity>of(MusketBallEntity::new, MobCategory.MISC)
                    .sized(0.2F, 0.2F)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .build(new ResourceLocation(BlackpowderMod.MOD_ID, "musket_ball").toString()));

    public static final RegistryObject<EntityType<CannonballEntity>> CANNONBALL = ENTITIES.register("cannonball",
            () -> EntityType.Builder.<CannonballEntity>of(CannonballEntity::new, MobCategory.MISC)
                    .sized(0.45F, 0.45F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(new ResourceLocation(BlackpowderMod.MOD_ID, "cannonball").toString()));

    public static final RegistryObject<EntityType<FieldCannonEntity>> FIELD_CANNON = ENTITIES.register("field_cannon",
            () -> EntityType.Builder.<FieldCannonEntity>of(FieldCannonEntity::new, MobCategory.MISC)
                    .sized(1.45F, 1.15F)
                    .clientTrackingRange(10)
                    .updateInterval(2)
                    .build(new ResourceLocation(BlackpowderMod.MOD_ID, "field_cannon").toString()));
}
