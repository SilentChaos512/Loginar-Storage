package net.silentchaos512.loginar.entity;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.silentchaos512.loginar.block.urn.LoginarUrnBlockItem;
import net.silentchaos512.loginar.block.urn.UrnHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The loginar urns carried by a friendly loginar. Server-side only.
 */
public class CarriedUrns {
    /** How many urns a loginar can carry. */
    public static final int SIZE = 4;

    private static final String NBT_URNS = "CarriedUrns";
    private static final String NBT_LAST_USED = "LastUsedUrn";

    private final NonNullList<ItemStack> urns = NonNullList.withSize(SIZE, ItemStack.EMPTY);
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

    /**
     * Gets the actual stack in the slot, not a copy.
     */
    public ItemStack get(int slot) {
        return slot >= 0 && slot < SIZE ? urns.get(slot) : ItemStack.EMPTY;
    }

    public boolean isEmpty() {
        return urns.stream().allMatch(ItemStack::isEmpty);
    }

    public boolean isFull() {
        return urns.stream().noneMatch(ItemStack::isEmpty);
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
            if (urns.get(i).isEmpty()) {
                urns.set(i, urn.copyWithCount(1));
                lastUsedSlot = i;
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
        if (!get(lastUsedSlot).isEmpty()) {
            return lastUsedSlot;
        }
        for (int i = 0; i < SIZE; ++i) {
            if (!urns.get(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Empties every slot. The returned urns are copies, so anything still using the originals cannot duplicate items.
     */
    public List<ItemStack> removeAll() {
        List<ItemStack> removed = new ArrayList<>();
        for (int i = 0; i < SIZE; ++i) {
            ItemStack urn = urns.set(i, ItemStack.EMPTY);
            if (!urn.isEmpty()) {
                removed.add(urn.copy());
            }
        }
        lastUsedSlot = 0;
        return removed;
    }

    public void save(ValueOutput output) {
        if (!isEmpty()) {
            UrnHelper.saveAllItems(output, NBT_URNS, urns, false);
            output.putInt(NBT_LAST_USED, getLastUsedSlot());
        }
    }

    public void load(ValueInput input) {
        Collections.fill(urns, ItemStack.EMPTY);
        UrnHelper.loadAllItems(input, NBT_URNS, urns);
        lastUsedSlot = input.getIntOr(NBT_LAST_USED, 0);
    }
}
