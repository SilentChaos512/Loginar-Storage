package net.silentchaos512.loginar.client.model;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.silentchaos512.loginar.LoginarMod;

/**
 * Layer definitions for loginar armor. These are baked into a regular {@link LoginarModel}, so the armor is animated
 * along with the loginar.
 */
public final class LoginarArmorModel {
    public static final ModelLayerLocation BODY_LAYER_LOCATION = new ModelLayerLocation(LoginarMod.getId("loginar"), "armor");
    public static final ModelLayerLocation BOOTS_LAYER_LOCATION = new ModelLayerLocation(LoginarMod.getId("loginar"), "boots");

    private LoginarArmorModel() {}

    public static LayerDefinition createBodyArmorLayer() {
        CubeDeformation plating = new CubeDeformation(0.6f);
        CubeListBuilder body = CubeListBuilder.create()
                // Dome and cap
                .texOffs(0, 0).addBox(-6f, -18f, -6f, 12f, 10f, 12f, plating)
                .texOffs(0, 37).addBox(-4f, -20f, -4f, 8f, 2f, 8f, plating)
                // Rim
                .texOffs(0, 22).addBox(-6.5f, -9f, -6.5f, 13f, 2f, 13f, plating)
                // Cloth skirt, which hangs below the rim
                .texOffs(0, 47).addBox(-6.5f, -8f, -6.5f, 13f, 4f, 13f, new CubeDeformation(0.3f));
        return LayerDefinition.create(LoginarModel.createMeshDefinition(body, CubeListBuilder.create()), 64, 64);
    }

    public static LayerDefinition createBootsLayer() {
        // The same boot is used for all six tentacles. The tentacles are 8 pixels long and start at -1.
        CubeListBuilder boot = CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1f, 3f, -1f, 2f, 4f, 2f, new CubeDeformation(0.4f))
                .texOffs(8, 0).addBox(-1f, 3f, -1f, 2f, 1f, 2f, new CubeDeformation(0.65f));
        return LayerDefinition.create(LoginarModel.createMeshDefinition(CubeListBuilder.create(), boot), 32, 16);
    }
}
