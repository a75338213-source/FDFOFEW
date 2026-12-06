package com.rpgmod;

import com.rpgmod.client.ClientInit;
import com.rpgmod.effect.ModEffects;
import com.rpgmod.net.Network;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(RpgMod.MODID)
public class RpgMod {
    public static final String MODID = "rpgmod";

    public RpgMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEffects.EFFECTS.register(bus);
        Network.init();
        MinecraftForge.EVENT_BUS.register(new ServerEvents());
        MinecraftForge.EVENT_BUS.addListener(RpgCommands::register);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientInit.init(bus);
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
