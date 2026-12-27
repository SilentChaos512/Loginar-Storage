package net.silentchaos512.loginar.block.urn;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ComponentItemHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerCopySlot;
import net.silentchaos512.loginar.setup.LsDataComponents;
import net.silentchaos512.loginar.setup.LsMenuTypes;

public class LoginarUrnBackpackMenu extends AbstractLoginarUrnMenu {
    private final ItemStack item;
    private final IItemHandler itemHandler;
    private final int containerRows;
    /** Where the open urn is in the player's inventory, or -1 if it is not there. */
    private final int urnInventorySlot;
    /** The menu slot that holds the open urn, or -1 if it is not in any (offhand). */
    private final int urnSlot;

    public LoginarUrnBackpackMenu(int windowId, Inventory playerInventory, RegistryFriendlyByteBuf data) {
        this(windowId, playerInventory, ItemStack.STREAM_CODEC.decode(data), data.readVarInt());
    }

    public LoginarUrnBackpackMenu(int windowId, Inventory playerInventory, ItemStack itemIn) {
        this(windowId, playerInventory, itemIn, findInventorySlot(playerInventory, itemIn));
    }

    private LoginarUrnBackpackMenu(int windowId, Inventory playerInventory, ItemStack itemIn, int urnInventorySlot) {
        super(LsMenuTypes.LOGINAR_URN_BACKPACK.get(), windowId, getUrnTypeFromItem(itemIn));
        this.item = itemIn;
        var size = urnType().totalInventorySize();
        var rowSize = urnType().size().width();
        this.itemHandler = new ComponentItemHandler(this.item, LsDataComponents.CONTAINED_ITEMS.get(), size);
        this.containerRows = this.itemHandler.getSlots() / rowSize;
        this.urnInventorySlot = urnInventorySlot;
        this.urnSlot = getMenuSlot(urnInventorySlot);
        int xOffsetPlayerInventory = urnType().renderInfo().playerInventoryXOffset();
        int yOffsetPlayerInventory = (containerRows - 4) * 18 + urnType().renderInfo().playerInventoryYOffset();

        addUrnInventorySlots(rowSize, this.containerRows, (slot, x, y) -> new BackpackSlot(this.itemHandler, slot, x, y));
        addPlayerInventorySlots(playerInventory, xOffsetPlayerInventory, yOffsetPlayerInventory);
    }

    /**
     * Finds the slot in the player's inventory that holds this exact stack, not just an equal one. Only works on the server,
     * because the client's copy of the open urn is never the same instance as the one in the inventory.
     *
     * @return The slot, or -1 if the stack is not in the inventory
     */
    static int findInventorySlot(Inventory playerInventory, ItemStack stack) {
        for (int i = 0; i < playerInventory.getContainerSize(); ++i) {
            if (playerInventory.getItem(i) == stack) {
                return i;
            }
        }
        return -1;
    }

    private int getMenuSlot(int playerInventorySlot) {
        if (playerInventorySlot < 0 || playerInventorySlot >= Inventory.INVENTORY_SIZE) {
            return -1;
        }
        // The hotbar comes first in the player's inventory, but last in the menu
        int hotbarSize = Inventory.getSelectionSize();
        int offset = playerInventorySlot < hotbarSize ? Inventory.INVENTORY_SIZE - hotbarSize : -hotbarSize;
        return this.itemHandler.getSlots() + playerInventorySlot + offset;
    }

    public int getRowCount() {return this.containerRows; }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);

        //noinspection ConstantConditions
        if (index == urnSlot || slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        if (!slot.mayPickup(player)) {
            return slot.getItem();
        }

        ItemStack itemstack;
        ItemStack itemstack1 = slot.getItem();
        itemstack = itemstack1.copy();
        int inventorySize = this.itemHandler.getSlots();

        if (index < inventorySize) {
            if (!this.moveItemStackTo(itemstack1, inventorySize, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(itemstack1, 0, inventorySize, false)) {
            return ItemStack.EMPTY;
        }

        if (itemstack1.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        return itemstack;
    }

    @Override
    public void clicked(int slotId, int dragType, ClickType clickTypeIn, Player player) {
        if (slotId < 0 || slotId > slots.size()) {
            super.clicked(slotId, dragType, clickTypeIn, player);
            return;
        }

        Slot slot = slots.get(slotId);
        if (!canTake(slotId, slot, dragType, player, clickTypeIn)) {
            return;
        }

        super.clicked(slotId, dragType, clickTypeIn, player);
    }

    public boolean canTake(int slotId, Slot slot, int button, Player player, ClickType clickType) {
        if (slotId == urnSlot) {
            return false;
        }

        // Swapping via number keys or the offhand key. The button is a slot in the player's inventory.
        if (clickType == ClickType.SWAP) {
            // Block swapping with container
            if (button == urnInventorySlot) {
                return false;
            }

            if (slotId <= itemHandler.getSlots() - 1) {
                return UrnHelper.canUrnStore(slot.getItem()) && UrnHelper.canUrnStore(player.getInventory().getItem(button));
            }
        }

        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        // The menu writes to this exact stack, so if the urn has been moved, any items added to it would be lost
        return player.level().isClientSide
                || !this.item.isEmpty() && this.urnInventorySlot >= 0 && player.getInventory().getItem(this.urnInventorySlot) == this.item;
    }

    public static class BackpackSlot extends ItemHandlerCopySlot {
        public BackpackSlot(IItemHandler container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return UrnHelper.canUrnStore(stack);
        }
    }
}
