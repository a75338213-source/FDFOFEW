package com.rpgmod.net;

import com.rpgmod.RpgMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

public final class Network {
    private Network() {}

    private static final int VERSION = 1;
    public static final SimpleChannel CHANNEL = ChannelBuilder
            .named(RpgMod.id("main"))
            .networkProtocolVersion(VERSION)
            .acceptedVersions(Channel.VersionTest.exact(VERSION))
            .simpleChannel();

    public static void init() {
        CHANNEL.messageBuilder(ChooseRacePacket.class, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ChooseRacePacket::encode).decoder(ChooseRacePacket::decode)
                .consumerMainThread(ChooseRacePacket::handle).add();
        CHANNEL.messageBuilder(AllocateStatPacket.class, NetworkDirection.PLAY_TO_SERVER)
                .encoder(AllocateStatPacket::encode).decoder(AllocateStatPacket::decode)
                .consumerMainThread(AllocateStatPacket::handle).add();
        CHANNEL.messageBuilder(CastSkillPacket.class, NetworkDirection.PLAY_TO_SERVER)
                .encoder(CastSkillPacket::encode).decoder(CastSkillPacket::decode)
                .consumerMainThread(CastSkillPacket::handle).add();
        CHANNEL.messageBuilder(SyncDataPacket.class, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncDataPacket::encode).decoder(SyncDataPacket::decode)
                .consumerMainThread(SyncDataPacket::handle).add();
        CHANNEL.messageBuilder(OpenRaceScreenPacket.class, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(OpenRaceScreenPacket::encode).decoder(OpenRaceScreenPacket::decode)
                .consumerMainThread(OpenRaceScreenPacket::handle).add();
        CHANNEL.messageBuilder(CooldownPacket.class, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(CooldownPacket::encode).decoder(CooldownPacket::decode)
                .consumerMainThread(CooldownPacket::handle).add();
    }

    public static void sendToServer(Object msg) {
        CHANNEL.send(msg, PacketDistributor.SERVER.noArg());
    }

    public static void sendTo(ServerPlayer p, Object msg) {
        CHANNEL.send(msg, PacketDistributor.PLAYER.with(p));
    }
}
