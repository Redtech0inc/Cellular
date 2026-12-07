package com.cellular.cellular.network;

import java.util.function.Supplier;

import com.cellular.cellular.machines.GeneSequencer.GeneSequencerEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;

public class ConvertGeneSequencePacket {
    private final BlockPos pos;
    private final ResourceLocation componentID;

    public ConvertGeneSequencePacket(BlockPos pos, ResourceLocation componentID) {
        this.pos = pos;
        this.componentID = componentID;
    }

    public static void register() {
        CellularNetwork.CHANNEL.registerMessage(
            CellularNetwork.packetID++,
            ConvertGeneSequencePacket.class,
            ConvertGeneSequencePacket::encode,
            ConvertGeneSequencePacket::decode,
            ConvertGeneSequencePacket::handle
        );
    }

    public static void encode(ConvertGeneSequencePacket msg, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(msg.pos);
        buffer.writeResourceLocation(msg.componentID);
    }

    public static ConvertGeneSequencePacket decode(FriendlyByteBuf buffer) {
        return new ConvertGeneSequencePacket(buffer.readBlockPos(), buffer.readResourceLocation());
    }

    public static void handle(ConvertGeneSequencePacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            Level level = player.level();
            BlockEntity blockEntity = level.getBlockEntity(msg.pos);

            if (blockEntity instanceof GeneSequencerEntity be) {
                be.convert(msg.componentID);
            }
        });

        ctx.get().setPacketHandled(true);
    }
}
