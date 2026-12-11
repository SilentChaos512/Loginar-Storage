package net.silentchaos512.loginar.item.container;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.loginar.setup.LsDataComponents;

import javax.annotation.Nonnull;
import java.util.function.Predicate;

public class ContainerItemMenu extends AbstractContainerMenu {
    private final ItemStack item;
    private final int inventorySize;
    private final Class<? extends IContainerItem> containerItemClass;
    private int blocked = -1;

    public <T extends Item & IContainerItem> ContainerItemMenu(int id, Inventory playerInventory, MenuType<?> containerType, Class<T> containerItemClass) {
        super(containerType, id);
        this.item = getHeldContainerItem(playerInventory.player, containerItemClass);
        this.inventorySize = containerItemClass.cast(this.item.getItem()).getInventorySize(this.item);
        this.containerItemClass = containerItemClass;

        Predicate<ItemStack> validItems = s -> containerItemClass.cast(this.item.getItem()).canStore(s);

        for (int i = 0; i < this.inventorySize; ++i) {
            int x = 8 + 18 * (i % 9);
            int y = 18 + 18 * (i / 9);
            addSlot(new ComponentContainerSlot(this.item, LsDataComponents.CONTAINED_ITEMS.get(), this.inventorySize, i, x, y) {
                @Override
                public boolean mayPlace(@Nonnull ItemStack stack) {
                    return validItems.test(stack);
                }
            });
        }

        final int rowCount = this.inventorySize / 9;
        final int yOffset = (rowCount - 4) * 18;

        // Player inventory
        for (int y = 0; y < 3; ++y) {
            for (int x = 0; x < 9; ++x) {
                addSlot(new Slot(playerInventory, x + y * 9 + 9, 8 + x * 18, 103 + y * 18 + yOffset, Slot.Section.INVENTORY));
            }
        }

        // Hotbar
        for (int x = 0; x < 9; ++x) {
            Slot slot = addSlot(new Slot(playerInventory, x, 8 + x * 18, 161 + yOffset, Slot.Section.HOTBAR) {
                @Override
                public boolean mayPickup(Player playerIn) {
                    return index != blocked;
                }
            });

            if (x == playerInventory.getSelectedSlot() && ItemStack.matches(playerInventory.getSelectedItem(), this.item)) {
                blocked = slot.index;
            }
        }
    }

    ItemStack getItem() {
        return this.item;
    }

    private static ItemStack getHeldContainerItem(Player player, Class<? extends Item> itemClass) {
        if (itemClass.isInstance(player.getMainHandItem().getItem()))
            return player.getMainHandItem();
        if (itemClass.isInstance(player.getOffhandItem().getItem()))
            return player.getOffhandItem();
        return ItemStack.EMPTY;
    }

    private boolean isContainerItem(ItemStack stack) {
        return this.containerItemClass.isInstance(stack.getItem());
    }

    public int getInventoryRows() {
        return this.inventorySize / 9;
    }

    @Override
    public boolean stillValid(Player playerIn) {
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player playerIn, int index) {
        Slot slot = this.getSlot(index);

        if (!slot.mayPickup(playerIn))
            return slot.getItem();

        if (index == blocked || !slot.hasItem())
            return ItemStack.EMPTY;

        ItemStack stack = slot.getItem();
        ItemStack newStack = stack.copy();

        int containerSlots = this.inventorySize;
        if (index < containerSlots) {
            if (!this.moveItemStackTo(stack, containerSlots, this.slots.size(), true))
                return ItemStack.EMPTY;
            slot.setChanged();
        } else if (!this.moveItemStackTo(stack, 0, containerSlots, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty())
            slot.set(ItemStack.EMPTY);
        else
            slot.setChanged();

        slot.onTake(playerIn, newStack);
        return newStack;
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
        if (slotId == blocked)
            return false;

        // Hotbar swapping via number keys
        if (clickType == ContainerInput.SWAP) {
            int hotbarId = this.inventorySize + 27 + button;
            // Block swapping with container
            if (blocked == hotbarId)
                return false;

            Slot hotbarSlot = getSlot(hotbarId);
            if (slotId <= this.inventorySize - 1)
                return !isContainerItem(slot.getItem()) && !isContainerItem(hotbarSlot.getItem());
        }

        return true;
    }
}
