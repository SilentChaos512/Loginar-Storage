package net.silentchaos512.loginar.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.entity.CarriedUrns;
import net.silentchaos512.loginar.entity.CarriedUrnsMenu;
import net.silentchaos512.loginar.util.TextUtil;

import java.util.ArrayList;
import java.util.List;

public class CarriedUrnsScreen extends AbstractContainerScreen<CarriedUrnsMenu> {
    private static final Identifier TEXTURE = LoginarMod.getId("textures/gui/carried_urns.png");
    private static final int BUTTON_WIDTH = 32;
    private static final int BUTTON_HEIGHT = 14;
    private static final int BUTTON_Y = 38;

    private final List<Button> openButtons = new ArrayList<>();

    public CarriedUrnsScreen(CarriedUrnsMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 148);
        this.inventoryLabelY = 55;
    }

    @Override
    protected void init() {
        super.init();
        this.openButtons.clear();
        for (int i = 0; i < CarriedUrns.SIZE; ++i) {
            final int slot = i;
            // Centered under the slot
            int x = this.leftPos + CarriedUrnsMenu.URN_SLOTS_X + slot * CarriedUrnsMenu.URN_SLOTS_SPACING + 8 - BUTTON_WIDTH / 2;
            this.openButtons.add(this.addRenderableWidget(
                    Button.builder(TextUtil.misc("carriedUrns.open"), button -> openUrn(slot))
                            .bounds(x, this.topPos + BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT)
                            .build()
            ));
        }
        updateButtons();
    }

    private void openUrn(int slot) {
        if (this.minecraft.gameMode != null && this.minecraft.player != null && this.menu.clickMenuButton(this.minecraft.player, slot)) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, slot);
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        updateButtons();
    }

    private void updateButtons() {
        for (int i = 0; i < this.openButtons.size(); ++i) {
            this.openButtons.get(i).active = this.menu.canOpenUrn(i);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
    }
}
