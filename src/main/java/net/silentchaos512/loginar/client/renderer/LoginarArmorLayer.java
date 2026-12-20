package net.silentchaos512.loginar.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.client.model.LoginarArmorModel;
import net.silentchaos512.loginar.client.model.LoginarModel;
import net.silentchaos512.loginar.entity.Loginar;
import net.silentchaos512.loginar.item.LoginarArmor;

public class LoginarArmorLayer<T extends LivingEntity & Loginar> extends RenderLayer<T, LoginarModel<T>> {
    // The dyeable part, which is the same for all materials
    private static final ResourceLocation CLOTH_TEXTURE = LoginarMod.getId("textures/entity/equipment/loginar/armor/cloth.png");
    private static final int WHITE = 0xFFFFFFFF;

    private final LoginarModel<T> bodyModel;
    private final LoginarModel<T> bootsModel;

    public LoginarArmorLayer(RenderLayerParent<T, LoginarModel<T>> parent, EntityModelSet modelSet) {
        super(parent);
        this.bodyModel = new LoginarModel<>(modelSet.bakeLayer(LoginarArmorModel.BODY_LAYER_LOCATION));
        this.bootsModel = new LoginarModel<>(modelSet.bakeLayer(LoginarArmorModel.BOOTS_LAYER_LOCATION));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!entity.isBaby()) {
            this.bodyModel.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            this.bootsModel.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            renderArmor(poseStack, buffers, packedLight, entity, EquipmentSlot.BODY, this.bodyModel);
            renderArmor(poseStack, buffers, packedLight, entity, EquipmentSlot.FEET, this.bootsModel);
        }
    }

    private void renderArmor(PoseStack poseStack, MultiBufferSource buffers, int packedLight, T entity, EquipmentSlot slot, LoginarModel<T> model) {
        ItemStack stack = entity.getItemBySlot(slot);
        if (!(stack.getItem() instanceof LoginarArmor armor) || armor.getSlot() != slot) {
            return;
        }
        this.getParentModel().copyPropertiesTo(model);
        if (slot == EquipmentSlot.BODY) {
            renderModel(poseStack, buffers, RenderType.armorCutoutNoCull(CLOTH_TEXTURE), packedLight, model, DyedItemColor.getOrDefault(stack, DyedItemColor.LEATHER_COLOR));
        }
        renderModel(poseStack, buffers, RenderType.armorCutoutNoCull(armor.getTexture(stack)), packedLight, model, armor.getTextureColor(stack));
        if (stack.hasFoil()) {
            renderModel(poseStack, buffers, RenderType.armorEntityGlint(), packedLight, model, WHITE);
        }
    }

    private static void renderModel(PoseStack poseStack, MultiBufferSource buffers, RenderType renderType, int packedLight, LoginarModel<?> model, int color) {
        model.renderToBuffer(poseStack, buffers.getBuffer(renderType), packedLight, OverlayTexture.NO_OVERLAY, color);
    }
}
