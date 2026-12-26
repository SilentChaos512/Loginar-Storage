package net.silentchaos512.loginar.entity;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.silentchaos512.loginar.block.urn.LoginarUrnBlockItem;
import net.silentchaos512.loginar.block.urn.UrnHelper;
import net.silentchaos512.loginar.setup.LsDataComponents;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The loginar urns carried by a friendly loginar. Server-side only.
 */
public class CarriedUrns extends SimpleContainer {
    /** How many urns a loginar can carry. */
    public static final int SIZE = 4;

    private static final String NBT_URNS = "CarriedUrns";
    private static final String NBT_LAST_USED = "LastUsedUrn";

    private int lastUsedSlot = 0;

    /**
     * Whether loginars can carry this item. Urns with an unopened loot table are refused, because their contents do not
     * exist until they are placed and opened.
     */
    public static boolean canCarry(ItemStack stack) {
        return stack.getItem() instanceof LoginarUrnBlockItem && !hasUnopenedLoot(stack);
    }

    private static boolean hasUnopenedLoot(ItemStack stack) {
        if (stack.has(DataComponents.CONTAINER_LOOT)) {
            return true;
        }
        var blockEntityData = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        return blockEntityData != null && blockEntityData.copyTagWithoutId().contains("LootTable");
    }

    public CarriedUrns() {
        super(SIZE);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        super.setItem(slot, stack);
        if (!stack.isEmpty()) {
            setLastUsedSlot(slot);
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return canCarry(stack);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    public boolean isFull() {
        return getItems().stream().noneMatch(ItemStack::isEmpty);
    }

    /**
     * Puts a copy of the urn in the first free slot. Does not change the given stack.
     *
     * @return True if the urn was added
     */
    public boolean add(ItemStack urn) {
        if (!canCarry(urn)) {
            return false;
        }
        for (int i = 0; i < SIZE; ++i) {
            if (getItem(i).isEmpty()) {
                setItem(i, urn.copyWithCount(1));
                return true;
            }
        }
        return false;
    }

    /**
     * Gets the slot of the last urn used, or the first remaining urn if that one is gone.
     *
     * @return The slot, or -1 if there are no urns
     */
    public int getLastUsedSlot() {
        if (!getItem(lastUsedSlot).isEmpty()) {
            return lastUsedSlot;
        }
        for (int i = 0; i < SIZE; ++i) {
            if (!getItem(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    public void setLastUsedSlot(int slot) {
        lastUsedSlot = Math.clamp(slot, 0, SIZE - 1);
    }

    /**
     * Gets the urn that is shown on the loginar's head, which is the last one used.
     */
    public ItemStack getVisibleUrn() {
        int slot = getLastUsedSlot();
        return slot < 0 ? ItemStack.EMPTY : getItem(slot);
    }

    /**
     * Copies only what affects how an urn looks. The contents can be huge, so they must not be sent to every nearby
     * player.
     */
    public static ItemStack copyAppearance(ItemStack urn) {
        if (urn.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack copy = new ItemStack(urn.getItem());
        copy.set(LsDataComponents.URN_CLAY_COLOR, urn.get(LsDataComponents.URN_CLAY_COLOR));
        copy.set(LsDataComponents.URN_GEM_COLOR, urn.get(LsDataComponents.URN_GEM_COLOR));
        return copy;
    }

    public static boolean hasSameAppearance(ItemStack first, ItemStack second) {
        return first.getItem() == second.getItem()
                && Objects.equals(first.get(LsDataComponents.URN_CLAY_COLOR), second.get(LsDataComponents.URN_CLAY_COLOR))
                && Objects.equals(first.get(LsDataComponents.URN_GEM_COLOR), second.get(LsDataComponents.URN_GEM_COLOR));
    }

    /**
     * Empties every slot. The returned urns are copies, so anything still using the originals cannot duplicate items.
     */
    public List<ItemStack> removeAll() {
        List<ItemStack> removed = new ArrayList<>();
        for (int i = 0; i < SIZE; ++i) {
            ItemStack urn = removeItemNoUpdate(i);
            if (!urn.isEmpty()) {
                removed.add(urn.copy());
            }
        }
        lastUsedSlot = 0;
        return removed;
    }

    public void save(ValueOutput output) {
        if (!isEmpty()) {
            UrnHelper.saveAllItems(output, NBT_URNS, getItems(), false);
            output.putInt(NBT_LAST_USED, getLastUsedSlot());
        }
    }

    public void load(ValueInput input) {
        clearContent();
        UrnHelper.loadAllItems(input, NBT_URNS, getItems());
        setLastUsedSlot(input.getIntOr(NBT_LAST_USED, 0));
    }
}
