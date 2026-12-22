package com.pasha.blackpowder.client;

import com.pasha.blackpowder.BlackpowderMod;
import com.pasha.blackpowder.client.model.FieldCannonModel;
import com.pasha.blackpowder.client.renderer.FieldCannonRenderer;
import com.pasha.blackpowder.item.FlintlockRifleItem;
import com.pasha.blackpowder.registry.ModEntities;
import com.pasha.blackpowder.registry.ModItems;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = BlackpowderMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            EntityRenderers.register(ModEntities.FIELD_CANNON.get(), FieldCannonRenderer::new);
            EntityRenderers.register(ModEntities.CANNONBALL.get(),
                    ctx -> new ThrownItemRenderer<>(ctx, 1.35F, false));
            EntityRenderers.register(ModEntities.MUSKET_BALL.get(),
                    ctx -> new ThrownItemRenderer<>(ctx, 0.45F, false));

            ItemProperties.register(ModItems.FLINTLOCK_RIFLE.get(),
                    new ResourceLocation(BlackpowderMod.MOD_ID, "loaded"),
                    (stack, level, entity, seed) -> FlintlockRifleItem.isLoaded(stack) ? 1.0F : 0.0F);
        });
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(FieldCannonModel.LAYER_LOCATION, FieldCannonModel::createBodyLayer);
    }
}
