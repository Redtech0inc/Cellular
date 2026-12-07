package com.cellular.cellular.fungi.psychedelic_mushroom;

import org.joml.Vector3f;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class PsychicPerception extends MobEffect {

    public PsychicPerception(){
        super(MobEffectCategory.HARMFUL, 0xED5BD1);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if(entity.level().isClientSide) return;

        ServerLevel level = (ServerLevel)entity.level();
        RandomSource random = level.getRandom();

        Vec3 pos = entity.position();

        level.sendParticles(
            new DustParticleOptions(
                new Vector3f(
                    random.nextFloat(),
                    random.nextFloat(),
                    random.nextFloat()
                ),
                1
            ),
            pos.x, pos.y, pos.z,
            5, //count
            0.25,1,0.25, //spread
            0.2 //speed
        );
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}