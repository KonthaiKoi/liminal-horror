package com.example.horror.client.renderer;

import com.example.horror.entity.EntityKind;
import com.example.horror.entity.HorrorEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** Glowing eyes come from the _glowmask textures. */
public class HorrorRenderer extends GeoEntityRenderer<HorrorEntity> {
    public HorrorRenderer(EntityRendererProvider.Context context) {
        super(context, new HorrorGeoModel());
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
        this.shadowRadius = 0.4F;
    }

    @Override
    public void render(HorrorEntity mob, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            // the follower is only visible when it is almost touching you
            if (mob.kind() == EntityKind.FOLLOWER && !mob.isCurrentlyGlowing() && mob.distanceTo(mc.player) > 5) return;
            // the flicker drops out for half a second at a time
            if (mob.kind() == EntityKind.FLICKER && (mob.tickCount + mob.getId()) % 70 < 10) return;
        }
        super.render(mob, yaw, partial, pose, buffers, light);
    }
}
