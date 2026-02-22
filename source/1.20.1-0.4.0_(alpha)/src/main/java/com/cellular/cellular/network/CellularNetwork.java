package com.cellular.cellular.network;

import com.cellular.cellular.Cellular;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class CellularNetwork {

    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "main"),
        ()->PROTOCOL,
        PROTOCOL::equals,
        PROTOCOL::equals
    );

    /*public class HeatLevelPacketNetwork{

        public static int packetID = 0;

        public static void register(){
            CHANNEL.registerMessage(
                packetID++,
                HeatLevelPacket.class,
                HeatLevelPacket::encode,
                HeatLevelPacket::decode,
                HeatLevelPacket::handle
            );
        }
    }*/
}
