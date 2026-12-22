package com.pasha.blackpowder.network;

import com.pasha.blackpowder.entity.FieldCannonEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CannonControlPacket {
    private final float forwardInput;
    private final boolean firePressed;

    public CannonControlPacket(float forwardInput, boolean firePressed) {
        this.forwardInput = forwardInput;
        this.firePressed = firePressed;
    }

    public static void encode(CannonControlPacket msg, FriendlyByteBuf buf) {
        buf.writeFloat(msg.forwardInput);
        buf.writeBoolean(msg.firePressed);
    }

    public static CannonControlPacket decode(FriendlyByteBuf buf) {
        return new CannonControlPacket(buf.readFloat(), buf.readBoolean());
    }

    public static void handle(CannonControlPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ServerPlayer player = ctx.getSender();
        if (player != null && player.getVehicle() instanceof FieldCannonEntity cannon) {
            cannon.setDriverInput(msg.forwardInput);
            if (msg.firePressed) {
                cannon.tryFire(player);
            }
        }
        ctx.setPacketHandled(true);
    }
}
