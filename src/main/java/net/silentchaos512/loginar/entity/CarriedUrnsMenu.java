package net.silentchaos512.loginar.entity;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.loginar.setup.LsCriteriaTriggers;
import net.silentchaos512.loginar.setup.LsMenuTypes;
import org.jetbrains.annotations.Nullable;

/**
 * Lets the owner add, remove, and open the urns carried by a friendly loginar.
 */
public class CarriedUrnsMenu extends AbstractContainerMenu {
    public static final int URN_SLOTS_X = 26;
    public static final int URN_SLOTS_Y = 20;
    /** Distance between the left edges of the urn slots. */
    public static final int URN_SLOTS_SPACING = 36;

    private static final int INVENTORY_X = 8;
    private static final int INVENTORY_Y = 66;
    private static final int HOTBAR_Y = 124;

    /** Null on the client. */
    @Nullable
    private final FriendlyLoginar loginar;

    /** Client-side constructor. The server syncs the urns. */
    public CarriedUrnsMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, null, new SimpleContainer(CarriedUrns.SIZE));
    }

    public CarriedUrnsMenu(int containerId, Inventory playerInventory, FriendlyLoginar loginar) {
        this(containerId, playerInventory, loginar, loginar.getCarriedUrns());
    }

    private CarriedUrnsMenu(int containerId, Inventory playerInventory, @Nullable FriendlyLoginar loginar, Container urns) {
        super(LsMenuTypes.CARRIED_URNS.get(), containerId);
        this.loginar = loginar;

        for (int i = 0; i < CarriedUrns.SIZE; ++i) {
            this.addSlot(new UrnSlot(playerInventory.player, urns, i, URN_SLOTS_X + i * URN_SLOTS_SPACING, URN_SLOTS_Y));
        }
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, INVENTORY_X + col * 18, INVENTORY_Y + row * 18, Slot.Section.INVENTORY));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInventory, col, INVENTORY_X + col * 18, HOTBAR_Y, Slot.Section.HOTBAR));
        }
    }

    public boolean isFor(FriendlyLoginar loginar) {
        return this.loginar == loginar;
    }

    public boolean canOpenUrn(int slot) {
        return slot >= 0 && slot < CarriedUrns.SIZE && this.getSlot(slot).hasItem();
    }

    /**
     * Opens the urn in the slot with the same number as the button.
     */
    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (!canOpenUrn(buttonId)) {
            return false;
        }
        if (this.loginar != null && player instanceof ServerPlayer serverPlayer) {
            this.loginar.openCarriedUrn(serverPlayer, buttonId);
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < CarriedUrns.SIZE) {
            if (!this.moveItemStackTo(stack, CarriedUrns.SIZE, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stack, 0, CarriedUrns.SIZE, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.loginar == null || this.loginar.canAccessUrns(player);
    }

    private static class UrnSlot extends Slot {
        private final Player player;

        UrnSlot(Player player, Container container, int slot, int x, int y) {
            super(container, slot, x, y, Slot.Section.CONTAINER);
            this.player = player;
        }

        @Override
        public void setByPlayer(ItemStack stack, ItemStack previous) {
            super.setByPlayer(stack, previous);
            if (!stack.isEmpty() && this.player instanceof ServerPlayer serverPlayer) {
                LsCriteriaTriggers.GAVE_URN_TO_LOGINAR.get().trigger(serverPlayer);
            }
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return CarriedUrns.canCarry(stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}
