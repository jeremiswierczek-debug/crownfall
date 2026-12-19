package com.crownfall.registry;

import com.crownfall.Crownfall;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ModParticles {
    public static final SimpleParticleType CRYSTAL_SPARK = reg("crystal_spark", FabricParticleTypes.simple());
    public static final SimpleParticleType GALE = reg("gale", FabricParticleTypes.simple());
    public static final SimpleParticleType WARNING_RUNE = reg("warning_rune", FabricParticleTypes.simple(true));
    public static final SimpleParticleType SHOCKWAVE = reg("shockwave", FabricParticleTypes.simple(true));
    public static final SimpleParticleType STORM_EMBER = reg("storm_ember", FabricParticleTypes.simple());

    private static SimpleParticleType reg(String name, SimpleParticleType type) {
        return Registry.register(BuiltInRegistries.PARTICLE_TYPE, Crownfall.id(name), type);
    }

    public static void init() {}
}
