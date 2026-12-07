package com.cellular.cellular.disease.effects;

import com.cellular.cellular.AllDamageTypes;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseContext;
import com.cellular.cellular.disease.DiseaseEffect;
import com.cellular.cellular.disease.DiseaseType;
import com.cellular.cellular.disease.DiseaseUtils;
import com.cellular.cellular.disease.EffectBehaviour;
import com.cellular.cellular.disease.diseaseTypes.DiseaseTypes;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;

public class CardiacArrest extends DiseaseEffect{

    private Holder<DamageType> damageTypeHolder = null;
    
    public CardiacArrest(){
        super(EffectBehaviour.PASSIVE);
    }

    @Override
    public void mutate(Level level, Disease disease, int severity, long specialTicksPassed, long age) {
        DiseaseUtils.mutate(level, disease, this);
    }

    @Override
    public void apply(Level level, DiseaseContext ctx, int severity) {
        if(damageTypeHolder == null) damageTypeHolder = level.registryAccess()
        .registryOrThrow(Registries.DAMAGE_TYPE)
        .getHolderOrThrow(AllDamageTypes.CARDIAC_ARREST);

        ctx.entity().hurt(new DamageSource(damageTypeHolder), Float.MAX_VALUE);
    }

    @Override
    public boolean canApply(Level level, DiseaseContext ctx, int severity, int randNum) {
        return randNum < severity;
    }

    @Override
    public int getGenerationWeight(DiseaseType type) {
        return type == DiseaseTypes.VIRUS.get() ? 4 : 2;
    }

    @Override
    public ResourceLocation getId() {
        return DiseaseEffects.CARDIAC_ARREST.getId();
    }

    @Override
    public Component getName() {
        return Component.translatable("disease.effect.cellular.cardiac_arrest").withStyle(ChatFormatting.DARK_RED);
    }
}
