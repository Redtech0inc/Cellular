package com.cellular.cellular.disease.effects;

import org.joml.Vector3f;

import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseContext;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.DiseaseType;
import com.cellular.cellular.disease.DiseaseUtils;
import com.cellular.cellular.disease.EffectBehaviour;
import com.cellular.cellular.helpers.LevelHandler;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class Bloatedness extends DiseaseEffect {

    public static final DustParticleOptions PARTICLES = new DustParticleOptions(
        new Vector3f(0.705f, 0.839f, 0.356f),
        4f
    );
    
    public Bloatedness(){
        super(EffectBehaviour.PASSIVE);
    }

    @Override
    public void apply(Level level, DiseaseContext ctx, int severity) {
        if(ctx.entity() == null) return;

        LivingEntity target = ctx.entity();

        target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 15, 2,false,false,false));

        Vec3 targetPos = target.position();

        if(level.getRandom().nextDouble() < 0.1){
            LevelHandler.spawnItemStack(level, targetPos, new ItemStack(Items.BROWN_DYE));
        }

        if(!level.isClientSide){
            ((ServerLevel)level).sendParticles(
                PARTICLES,
                targetPos.x, targetPos.y+0.5, targetPos.z,
                5,
                0.25, 0.25, 0.25,
                0.2
            );
        }
    }

    @Override
    public void mutate(Level level, Disease disease, int severity, long specialTicksPassed, long age) {
        DiseaseUtils.mutate(level, disease, this);
    }

    @Override
    public int getGenerationWeight(DiseaseType type) {
        return 12;
    }

    @Override
    public Component getName() {
        return Component.translatable("disease.effect.cellular.bloatedness").withStyle(ChatFormatting.YELLOW);
    }

    @Override
    public ResourceLocation getId() {
        return DiseaseEffects.BLOATEDNESS.getId();
    }
}
