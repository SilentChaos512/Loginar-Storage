package net.silentchaos512.loginar.block.urn;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.loginar.item.container.ComponentContainerSlot;
import net.silentchaos512.loginar.setup.LsDataComponents;
import net.silentchaos512.loginar.setup.LsMenuTypes;

public class LoginarUrnBackpackMenu extends AbstractLoginarUrnMenu {
    private final ItemStack item;
    private final int inventorySize;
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
        this.inventorySize = size;
        this.containerRows = size / rowSize;
        this.urnInventorySlot = urnInventorySlot;
        this.urnSlot = getMenuSlot(urnInventorySlot);
        int xOffsetPlayerInventory = urnType().renderInfo().playerInventoryXOffset();
        int yOffsetPlayerInventory = (containerRows - 4) * 18 + urnType().renderInfo().playerInventoryYOffset();

        addUrnInventorySlots(rowSize, this.containerRows, (slot, x, y) -> new BackpackSlot(this.item, this.inventorySize, slot, x, y));
        addPlayerInventorySlots(playerInventory, xOffsetPlayerInventory, yOffsetPlayerInventory);
    }

    /**
     * Writes the data read by the client-side constructor.
     */
    public static void writeClientData(RegistryFriendlyByteBuf buf, ItemStack urn, Inventory playerInventory) {
        ItemStack.STREAM_CODEC.encode(buf, urn);
        buf.writeVarInt(findInventorySlot(playerInventory, urn));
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
        return this.inventorySize + playerInventorySlot + offset;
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
        int inventorySize = this.inventorySize;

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
    public void clicked(int slotIndex, int buttonNum, ContainerInput containerInput, Player player) {
        if (slotIndex < 0 || slotIndex > slots.size()) {
            super.clicked(slotIndex, buttonNum, containerInput, player);
            return;
        }

        Slot slot = slots.get(slotIndex);
        if (!canTake(slotIndex, slot, buttonNum, player, containerInput)) {
            return;
        }

        super.clicked(slotIndex, buttonNum, containerInput, player);
    }

    public boolean canTake(int slotId, Slot slot, int button, Player player, ContainerInput clickType) {
        if (slotId == urnSlot) {
            return false;
        }

        // Swapping via number keys or the offhand key. The button is a slot in the player's inventory.
        if (clickType == ContainerInput.SWAP) {
            // Block swapping with container
            if (button == urnInventorySlot) {
                return false;
            }

            if (slotId <= this.inventorySize - 1) {
                return UrnHelper.canUrnStore(slot.getItem()) && UrnHelper.canUrnStore(player.getInventory().getItem(button));
            }
        }

        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        // The menu writes to this exact stack, so if the urn has been moved, any items added to it would be lost
        return player.level().isClientSide()
                || !this.item.isEmpty() && this.urnInventorySlot >= 0 && player.getInventory().getItem(this.urnInventorySlot) == this.item;
    }

    public static class BackpackSlot extends ComponentContainerSlot {
        public BackpackSlot(ItemStack urn, int containerSize, int slot, int x, int y) {
            super(urn, LsDataComponents.CONTAINED_ITEMS.get(), containerSize, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return UrnHelper.canUrnStore(stack);
        }
    }
}
