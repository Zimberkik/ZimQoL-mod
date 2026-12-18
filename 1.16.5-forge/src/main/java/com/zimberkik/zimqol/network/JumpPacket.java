package com.zimberkik.zimqol.network;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;
import java.util.function.Supplier;

public class JumpPacket {
    private final double x, y, z;

    public JumpPacket(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public JumpPacket(PacketBuffer buf) {
        this.x = buf.readDouble();
        this.y = buf.readDouble();
        this.z = buf.readDouble();
    }

    public void toBytes(PacketBuffer buf) {
        buf.writeDouble(x);
        buf.writeDouble(y);
        buf.writeDouble(z);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayerEntity player = ctx.get().getSender();
            if (player != null) {
                // Жестко синхронизируем скорость с сервером
                player.setDeltaMovement(x, y, z);
                player.hurtMarked = true; 
                player.fallDistance = 0.0F;
            }
        });
        ctx.get().setPacketHandled(true);
    }
}