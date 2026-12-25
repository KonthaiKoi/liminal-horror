package com.example.horror.client.renderer;

import com.example.horror.HorrorMod;
import com.example.horror.entity.HorrorEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class HorrorGeoModel extends GeoModel<HorrorEntity> {
    @Override
    public ResourceLocation getModelResource(HorrorEntity mob) {
        return HorrorMod.id("geo/" + mob.kind().id() + ".geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(HorrorEntity mob) {
        return HorrorMod.id("textures/entity/" + mob.kind().id() + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(HorrorEntity mob) {
        return HorrorMod.id("animations/" + mob.kind().id() + ".animation.json");
    }
}
