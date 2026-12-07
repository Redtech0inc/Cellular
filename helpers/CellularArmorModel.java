package com.cellular.cellular.helpers;

import com.cellular.cellular.Cellular;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class CellularArmorModel<T extends LivingEntity> extends HumanoidModel<T> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
        ResourceLocation.fromNamespaceAndPath(Cellular.MODID, "armor"),
        "main"
    );
    
    public CellularArmorModel(ModelPart root){
        super(root);
    }

    public static LayerDefinition createBodyLayer(){
        return LayerDefinition.create(
            HumanoidModel.createMesh(
                new CubeDeformation(0.1f), 
                0.0f
            ),
            64, 
            32
        );
    }
}
