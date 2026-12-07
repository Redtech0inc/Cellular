package com.cellular.cellular.disease.spreadTypes;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.cellular.cellular.Cellular;
import com.cellular.cellular.Config;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseContext;
import com.cellular.cellular.disease.Symptom;
import com.cellular.cellular.disease.SymptomSpreadType;
import com.cellular.cellular.disease.diseasetracker.DiseaseTracker;
import com.cellular.cellular.events.disease.DiseaseEventController;
import com.cellular.cellular.events.disease.SpreadEvent;
import com.cellular.cellular.helpers.LevelHandler;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class AirBorn implements SymptomSpreadType {

    public static final int RAY_RESOLUTION = 100;
    public static final ParticleOptions RAY_PARTICLES = new DustParticleOptions(
        new Vector3f(1.0F,0.0F,0.0F),
        0.25F
    );
    public static final ParticleOptions RAY_SKIP_PARTICLES = new DustParticleOptions(
        new Vector3f(1.0F,0.0F,0.0F),
        1.0F
    );
    
    @Override
    public void spread(Level level, Symptom symptom, int severity, int randomNum, DiseaseContext ctx, Disease disease, List<LivingEntity> targets) {
        DiseaseTracker tracker = DiseaseTracker.get(ctx.entity().getServer());
                        
        //List<LivingEntity> entities = getPossibleTargets(level, symptom, severity, ctx);
        List<LivingEntity> infected = new ArrayList<>();

        for(LivingEntity entity : targets){
            if(!symptom.canSpreadTo(entity, severity, ctx.specialTicksPassed(), ctx.age())) continue;

            if(randomNum >= symptom.spreadChance(severity, ctx.specialTicksPassed(), ctx.age())){
                tracker.infectUnchecked(entity, disease); //getPossibleTargets already checked
                infected.add(entity);
            }
        }
        if(!infected.isEmpty() && Config.LOG_SPREADING.get()) Cellular.LOGGER.info("{} spread trough the air due to {} with context {}",disease,symptom.getId().toString(),ctx);

        DiseaseEventController.fire(new SpreadEvent(level.getGameTime(), disease, level, symptom, severity, ctx.entity(), infected, null));
    }

    @Override
    public boolean canApply(Level level, Symptom symptom, int severity, int randomNum, DiseaseContext ctx) {
        return ctx.entity() != null;
    }

    @Override
    public List<LivingEntity> getPossibleTargets(Level level, Symptom symptom, int severity, DiseaseContext ctx) {
        List<LivingEntity> output = new ArrayList<>();

        double spreadRadius = symptom.spreadRadius(severity, ctx.specialTicksPassed(), ctx.age());
        double particleDisplayRadius = Math.min(20.0D, Math.max(100.0D, 2*spreadRadius));
        List<Entity> entities = LevelHandler.getEntitiesInRadius(level, ctx.entity().blockPosition(), spreadRadius, null);

        for(Entity entity : entities){
            if(entity.equals(ctx.entity())) continue;
            if(!(entity instanceof LivingEntity livingEntity)) continue;
            if(!DiseaseTracker.isEntityInfectable(livingEntity)) continue;

            //!HEY CHUCKLE F*CK YOU ADDED THIS STUPID LITTLE LINE TO BE FASTER BUT IF SOMEONE ASKS THIS IS THE REASON IT INFECTS THROUGH GLASS PANES!!!!
            //see if there is a block blocking the spread
            if(ctx.entity().getPosition(0.0F).distanceToSqr(entity.getPosition(0.0F)) < 1) { //skip cause there's prob. not a block betweene these entities
                if(Config.SHOW_RAYCASTS.get()){
                    ServerLevel server = (ServerLevel)level;

                    Vec3 targetPos = entity.getPosition(0.0F);

                    if(level.getNearestPlayer(targetPos.x, targetPos.y, targetPos.z, particleDisplayRadius, false) != null){
                        server.sendParticles(
                            RAY_SKIP_PARTICLES,
                            targetPos.x, targetPos.y, targetPos.z,
                            100,
                            0.25,1,0.25,
                            0
                        );
                    }
                }
            
                output.add(livingEntity);
                continue;
            }

            Vec3 infectedPos = ctx.entity().getPosition(0.0F);
            Vec3 targetPos = entity.getPosition(0.0F);
            Vec3 start = new Vec3(infectedPos.x, ctx.entity().getEyeY(), infectedPos.z);
            Vec3 end = new Vec3(targetPos.x, entity.getEyeY(), targetPos.z);

            BlockHitResult result = level.clip(new ClipContext(
                start,
                end,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.ANY,
                null
            ));

            if(Config.SHOW_RAYCASTS.get()){
                if(level.getNearestPlayer(start.x, start.y, start.z, particleDisplayRadius, false) != null){
                    ServerLevel server = (ServerLevel)level;
                    LevelHandler.drawParticleRay(server, start, result.getLocation(), RAY_PARTICLES, 10, RAY_RESOLUTION);
                }
            }

            if(result.getType().equals(HitResult.Type.MISS)) output.add(livingEntity);
        }

        return output;
    }

    public List<LivingEntity> getPossibleTargetsFast(Level level, Symptom symptom, int severity, DiseaseContext ctx, double ClipSkipTolerance) {
        List<LivingEntity> output = new ArrayList<>();

        double spreadRadius = symptom.spreadRadius(severity, ctx.specialTicksPassed(), ctx.age());
        double particleDisplayRadius = Math.min(20.0D, Math.max(100.0D, 2*spreadRadius));
        List<Entity> entities = LevelHandler.getEntitiesInRadius(level, ctx.entity().blockPosition(), spreadRadius, null);

        for(Entity entity : entities){
            if(entity.equals(ctx.entity())) continue;
            if(!(entity instanceof LivingEntity livingEntity)) continue;
            if(!DiseaseTracker.isEntityInfectable(livingEntity)) continue;

            if(ctx.entity().getPosition(1.0F).distanceToSqr(entity.getPosition(1.0F)) <= ClipSkipTolerance){ //only calculate block hits if distance is higher than the ClipSkipTolerance    
                if(Config.SHOW_RAYCASTS.get()){
                    ServerLevel server = (ServerLevel)level;

                    Vec3 targetPos = entity.getPosition(0.0F);

                    if(level.getNearestPlayer(targetPos.x, targetPos.y, targetPos.z, particleDisplayRadius, false) != null){
                        server.sendParticles(
                            RAY_SKIP_PARTICLES,
                            targetPos.x, targetPos.y, targetPos.z,
                            100,
                            0.25, 1, 0.25,
                            0
                        );
                    }
                }

                output.add(livingEntity);
                continue;
            }

            Vec3 infectedPos = ctx.entity().getPosition(0.0F);
            Vec3 targetPos = entity.getPosition(0.0F);
            Vec3 start = new Vec3(infectedPos.x, ctx.entity().getEyeY(), infectedPos.z);
            Vec3 end = new Vec3(targetPos.x, entity.getEyeY(), targetPos.z);

            BlockHitResult result = level.clip(new ClipContext(
                start,
                end,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.ANY,
                null
            ));

            if(Config.SHOW_RAYCASTS.get()){
                if(level.getNearestPlayer(start.x, start.y, start.z, particleDisplayRadius, false) != null){
                    ServerLevel server = (ServerLevel)level;
                    LevelHandler.drawParticleRay(server, start, result.getLocation(), RAY_PARTICLES, 10, RAY_RESOLUTION);
                }
            }

            if(result.getType().equals(HitResult.Type.MISS)) output.add(livingEntity);
        }

        return output;
    }
}