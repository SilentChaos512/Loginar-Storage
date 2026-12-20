package net.silentchaos512.loginar.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.silentchaos512.loginar.client.model.LoginarModel;
import net.silentchaos512.loginar.client.renderer.state.LoginarRenderState;
import net.silentchaos512.loginar.client.setup.LsEquipmentLayers;
import net.silentchaos512.loginar.client.setup.LsModelLayers;

public class LoginarArmorLayer extends RenderLayer<LoginarRenderState, LoginarModel<LoginarRenderState>> {
    private final LoginarModel<LoginarRenderState> bodyModel;
    private final LoginarModel<LoginarRenderState> bootsModel;
    private final EquipmentLayerRenderer equipmentRenderer;

    public LoginarArmorLayer(RenderLayerParent<LoginarRenderState, LoginarModel<LoginarRenderState>> renderer, EntityModelSet modelSet, EquipmentLayerRenderer equipmentRenderer) {
        super(renderer);
        this.bodyModel = new LoginarModel<>(modelSet.bakeLayer(LsModelLayers.LOGINAR_BODY_ARMOR));
        this.bootsModel = new LoginarModel<>(modelSet.bakeLayer(LsModelLayers.LOGINAR_BOOTS));
        this.equipmentRenderer = equipmentRenderer;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, LoginarRenderState state, float yRot, float xRot) {
        if (!state.isBaby) {
            submitArmor(LsEquipmentLayers.LOGINAR_BODY_LAYER.getValue(), bodyModel, state.bodyArmorItem, poseStack, submitNodeCollector, lightCoords, state);
            submitArmor(LsEquipmentLayers.LOGINAR_BOOTS_LAYER.getValue(), bootsModel, state.bootsItem, poseStack, submitNodeCollector, lightCoords, state);
        }
    }

    private void submitArmor(
            EquipmentClientInfo.LayerType layerType,
            LoginarModel<LoginarRenderState> model,
            ItemStack stack,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int lightCoords,
            LoginarRenderState state
    ) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable != null && equippable.assetId().isPresent()) {
            this.equipmentRenderer.renderLayers(
                    layerType,
                    equippable.assetId().get(),
                    model,
                    state,
                    stack,
                    poseStack,
                    submitNodeCollector,
                    lightCoords,
                    state.outlineColor
            );
        }
    }
}
