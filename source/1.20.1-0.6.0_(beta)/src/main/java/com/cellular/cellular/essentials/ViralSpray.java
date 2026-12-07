package com.cellular.cellular.essentials;

import java.util.ArrayList;
import java.util.List;

import com.cellular.cellular.AllItems;
import com.cellular.cellular.disease.Disease;
import com.cellular.cellular.disease.DiseaseUtils;
import com.cellular.cellular.disease.diseasetracker.DiseaseTracker;
import com.cellular.cellular.helpers.LevelHandler;
import com.cellular.cellular.helpers.SyringeItem;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ViralSpray extends Item {

    public static final ParticleOptions particles = ParticleTypes.SNEEZE;
    
    public ViralSpray(Properties args){
        super(args);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        
        if (level.isClientSide()) return InteractionResultHolder.fail(stack);

        ServerLevel serverLevel = (ServerLevel)level;

        CompoundTag tag = stack.getTag();
        if (tag == null || tag.isEmpty()) {
            return InteractionResultHolder.fail(stack);
        }

        List<Disease> diseases = SyringeItem.getDiseaseList(tag);

        if (diseases.isEmpty()) return InteractionResultHolder.fail(stack);

        int damage = stack.getDamageValue();

        if (damage < stack.getMaxDamage()){

            Vec3 eye = player.getEyePosition();
            Vec3 forward = player.getLookAngle().normalize();

            Vec3 center = eye.add(forward.scale(5));

            BlockHitResult result = level.clip(new ClipContext(
                eye,
                center,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.ANY,
                null
            ));

            if (!result.getType().equals(HitResult.Type.MISS)) {
                center = result.getLocation().add(forward.scale(-0.1));
                serverLevel.sendParticles(
                    particles, //particles
                    center.x, center.y, center.z, //position (x,y,z)
                    level.getRandom().nextInt(10, 31), //count
                    0, 0, 0, //spread (x,y,z)
                    0.025 //speed
                );
            }else serverLevel.sendParticles(
                particles, //particles
                center.x, center.y, center.z, //position (x,y,z)
                level.getRandom().nextInt(10, 41), //count
                2, 2, 2, //spread (x,y,z)
                0.025 //speed
            );

            List<LivingEntity> targets = new ArrayList<>();

            for (LivingEntity entity : LevelHandler.getLivingEntitiesInRadius(level, center, 4, null)) {

                Vec3 toEntity = entity.position().subtract(eye);

                double distance = toEntity.length();
                if (distance > 6) continue;

                toEntity = toEntity.normalize();

                if (forward.dot(toEntity) >= 0.866) {
                    targets.add(entity);
                    Vec3 entityPos = entity.getEyePosition(0.0F);
                    serverLevel.sendParticles(
                        particles,
                        entityPos.x, entityPos.y, entityPos.z,
                        2,
                        0, 0, 0, 
                        0.005
                    );
                }
            }

            for (Disease disease : diseases){
                List<LivingEntity> targetsOut = DiseaseUtils.filterProtectedEntities(targets, disease, center);
                
                if(!targetsOut.isEmpty()) DiseaseTracker.get(level.getServer()).infect(targetsOut, disease);
            }
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }
        if (damage+1 >= stack.getMaxDamage()) { //spray can is empty
            ItemStack output = new ItemStack(AllItems.EMPTY_SPRAY.get());
            return InteractionResultHolder.success(output);
        }
        player.getCooldowns().addCooldown(stack.getItem(), 10);
        return InteractionResultHolder.success(stack);
    }
}