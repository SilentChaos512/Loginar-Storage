package net.silentchaos512.loginar.entity;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.silentchaos512.loginar.block.urn.LoginarUrnBlockItem;
import net.silentchaos512.loginar.block.urn.UrnHelper;
import net.silentchaos512.loginar.setup.LsDataComponents;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.ToIntFunction;

/**
 * The loginar urns carried by a friendly loginar. Server-side only.
 */
public class CarriedUrns extends SimpleContainer {
    /** How many urns a loginar can carry. */
    public static final int SIZE = 4;

    private static final String NBT_URNS = "CarriedUrns";
    private static final String NBT_LAST_USED = "LastUsedUrn";

    private int lastUsedSlot = 0;

    // The last result of findMatch, and what it was based on
    private ItemStack matchedItem = ItemStack.EMPTY;
    private final @Nullable ItemContainerContents[] matchedContents = new ItemContainerContents[SIZE];
    private int matchedSlot = -1;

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
     * Finds the best urn to hold up for an item. Only considers urns that already contain the item. Prefers urns with a
     * partial stack of it, then urns with an empty slot.
     *
     * @return The slot, or -1 if no urn contains the item
     */
    public int findMatch(ItemStack item) {
        if (item.isEmpty()) {
            return -1;
        }
        if (isMatchCached(item)) {
            return matchedSlot;
        }

        matchedSlot = -1;
        int bestScore = 0;
        for (int i = 0; i < SIZE; ++i) {
            matchedContents[i] = getContents(i);
            int score = scoreMatch(getItem(i), item);
            if (score > bestScore) {
                bestScore = score;
                matchedSlot = i;
            }
        }
        matchedItem = item.copy();
        return matchedSlot;
    }

    /**
     * This is checked every tick while the owner looks at the loginar, so only search again if something has changed.
     */
    private boolean isMatchCached(ItemStack item) {
        for (int i = 0; i < SIZE; ++i) {
            // Contents are immutable, so any change will replace them
            if (matchedContents[i] != getContents(i)) {
                return false;
            }
        }
        return ItemStack.isSameItemSameComponents(matchedItem, item);
    }

    @Nullable
    private ItemContainerContents getContents(int slot) {
        return getItem(slot).get(LsDataComponents.CONTAINED_ITEMS);
    }

    /**
     * @return 3 for a partial stack, 2 for an empty slot, 1 if there is no room for more, or 0 if the item is not there
     */
    private static int scoreMatch(ItemStack urn, ItemStack item) {
        if (urn.isEmpty()) {
            return 0;
        }
        boolean found = false;
        boolean hasEmptySlot = false;
        for (ItemStack stack : UrnHelper.getItemsMutableCopy(urn)) {
            if (stack.isEmpty()) {
                hasEmptySlot = true;
            } else if (ItemStack.isSameItemSameComponents(stack, item)) {
                if (stack.getCount() < stack.getMaxStackSize()) {
                    return 3;
                }
                found = true;
            }
        }
        return !found ? 0 : hasEmptySlot ? 2 : 1;
    }

    /**
     * Counts how many of the item are in all the urns.
     */
    public int count(ItemStack item) {
        int count = 0;
        for (ItemStack urn : getItems()) {
            if (!urn.isEmpty()) {
                for (ItemStack stack : UrnHelper.getItemsMutableCopy(urn)) {
                    if (ItemStack.isSameItemSameComponents(stack, item)) {
                        count += stack.getCount();
                    }
                }
            }
        }
        return count;
    }

    /**
     * Stores items in the urns that already contain the item, starting with the best match. Shrinks the given stack by
     * the amount stored.
     *
     * @return The number of items stored
     */
    public int deposit(ItemStack stack) {
        final ItemStack template = stack.copy();
        return forEachMatch(template, items -> UrnHelper.insert(items, stack));
    }

    /**
     * Takes items from the urns, starting with the best match. The caller must give them to someone.
     *
     * @return The number of items taken, which is never more than max
     */
    public int withdraw(ItemStack template, int max) {
        int[] remaining = {max};
        return forEachMatch(template, items -> {
            int taken = UrnHelper.extract(items, template, remaining[0]);
            remaining[0] -= taken;
            return taken;
        });
    }

    /**
     * Changes the contents of every urn that contains the item, starting with the best match.
     *
     * @param action Changes the list of items, and returns how many were moved
     * @return The total number of items moved
     */
    private int forEachMatch(ItemStack template, ToIntFunction<NonNullList<ItemStack>> action) {
        final int first = findMatch(template);
        if (first < 0) {
            return 0;
        }
        int total = changeContents(first, action);
        for (int i = 0; i < SIZE; ++i) {
            if (i != first && scoreMatch(getItem(i), template) > 0) {
                total += changeContents(i, action);
            }
        }
        setLastUsedSlot(first);
        return total;
    }

    private int changeContents(int slot, ToIntFunction<NonNullList<ItemStack>> action) {
        ItemStack urn = getItem(slot);
        NonNullList<ItemStack> items = UrnHelper.getItemsMutableCopy(urn);
        int moved = action.applyAsInt(items);
        if (moved > 0) {
            urn.set(LsDataComponents.CONTAINED_ITEMS, ItemContainerContents.fromItems(items));
        }
        return moved;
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
