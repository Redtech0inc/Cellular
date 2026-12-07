package com.cellular.cellular.network;

import java.util.function.Supplier;

import com.cellular.cellular.machines.CrisprLab.CrisprLabEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;

public class ChangeCrisprDishPacket {

    private final BlockPos pos;

    public ChangeCrisprDishPacket(BlockPos pos) {
        this.pos = pos;
    }

    public static void register() {
        CellularNetwork.CHANNEL.registerMessage(
            CellularNetwork.packetID++,
            ChangeCrisprDishPacket.class,
            ChangeCrisprDishPacket::encode,
            ChangeCrisprDishPacket::decode,
            ChangeCrisprDishPacket::handle
        );
    }

    public static void encode(ChangeCrisprDishPacket msg, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(msg.pos);
    }

    public static ChangeCrisprDishPacket decode(FriendlyByteBuf buffer) {
        return new ChangeCrisprDishPacket(buffer.readBlockPos());
    }

    public static void handle(ChangeCrisprDishPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(()->{
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            Level level = player.level();
            BlockEntity blockEntity = level.getBlockEntity(msg.pos);

            if (blockEntity instanceof CrisprLabEntity lab){
                lab.changeCrisprDish();
            }
        });

        ctx.get().setPacketHandled(true);
    }
}
