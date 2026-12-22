package com.pasha.blackpowder.client;

import com.pasha.blackpowder.BlackpowderMod;
import com.pasha.blackpowder.entity.FieldCannonEntity;
import com.pasha.blackpowder.network.CannonControlPacket;
import com.pasha.blackpowder.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BlackpowderMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientForgeEvents {
    private static float lastForward = 0.0F;
    private static boolean wasFireDown = false;
    private static int syncCounter = 0;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || !(player.getVehicle() instanceof FieldCannonEntity)) {
            lastForward = 0.0F;
            wasFireDown = false;
            return;
        }

        float forward = 0.0F;
        if (mc.options.keyUp.isDown()) forward += 1.0F;
        if (mc.options.keyDown.isDown()) forward -= 1.0F;

        boolean fireDown = mc.options.keyJump.isDown();
        boolean fireTriggered = fireDown && !wasFireDown;
        wasFireDown = fireDown;

        if (forward != lastForward || fireTriggered || (++syncCounter % 4 == 0 && forward != 0.0F)) {
            ModNetwork.CHANNEL.sendToServer(new CannonControlPacket(forward, fireTriggered));
            lastForward = forward;
        }
    }
}
