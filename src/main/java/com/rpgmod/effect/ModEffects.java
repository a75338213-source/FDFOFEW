package com.rpgmod.effect;

import com.rpgmod.RpgMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModEffects {
    private ModEffects() {}

    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, RpgMod.MODID);

    public static final RegistryObject<MobEffect> NATURE_BUFF =
            EFFECTS.register("nature_buff", NatureBuffEffect::new);
}
