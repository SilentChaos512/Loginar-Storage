package net.silentchaos512.loginar.block.urn;

import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.silentchaos512.lib.util.Color;
import net.silentchaos512.loginar.setup.LsDataComponents;
import net.silentchaos512.loginar.setup.LsItems;
import net.silentchaos512.loginar.setup.LsTags;
import net.silentchaos512.loginar.setup.UrnTypes;
import net.silentchaos512.loginar.util.ItemStackUtil;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

public final class UrnHelper {
    public static final Color DEFAULT_CLAY_COLOR = new Color(0x985F45);
    public static final Color DEFAULT_GEM_COLOR = new Color(0x33EBCB);

    public static final String NBT_CLAY_COLOR = "ClayColor";
    public static final String NBT_GEM_COLOR = "GemColor";
    public static final String NBT_ITEMS = "Items";
    public static final String NBT_UPGRADES = "Upgrades";

    private UrnHelper() {
        throw new IllegalAccessError("Utility class");
    }

    public static boolean isUrn(ItemStack stack) {
        return stack.is(LsTags.Items.URNS);
    }

    public static boolean canUrnStore(ItemStack stack) {
        return !isUrn(stack) && !stack.is(LsTags.Items.URNS_CANNOT_STORE) && stack.canFitInsideContainerItems();
    }

    public static NonNullList<ItemStack> getItemsMutableCopy(ItemStack stack) {
        var items = stack.getOrDefault(LsDataComponents.CONTAINED_ITEMS, ItemContainerContents.EMPTY);
        return ItemStackUtil.createMutableCopyOfList(items, Objects.requireNonNull(UrnTypes.fromItem(stack)).totalInventorySize());
    }

    public static NonNullList<ItemStack> getUpgradesMutableCopy(ItemStack stack) {
        var upgrades = stack.getOrDefault(LsDataComponents.URN_UPGRADES, ItemContainerContents.EMPTY);
        return ItemStackUtil.createMutableCopyOfList(upgrades, Objects.requireNonNull(UrnTypes.fromItem(stack)).upgradeSlots());
    }

    public static boolean isUpgrade(ItemStack stack) {
        return stack.is(LsTags.Items.URN_UPGRADES);
    }

    public static boolean hasUpgrade(ItemStack urn, ItemLike upgrade) {
        var upgrades = urn.getOrDefault(LsDataComponents.URN_UPGRADES, ItemContainerContents.EMPTY);

        for (int i = 0; i < upgrades.getSlots(); ++i) {
            ItemStack item = ItemStackUtil.getStack(upgrades, i);
            if (item.is(upgrade.asItem())) {
                return true;
            }
        }
        return false;
    }

    public static int getUpgradeCount(ItemStack urn) {
        var upgrades = urn.getOrDefault(LsDataComponents.URN_UPGRADES, ItemContainerContents.EMPTY);
        return (int) upgrades.nonEmptyItemCopyStream().count();
    }

    public static int getMaxUpgradeCount(ItemStack urn) {
        UrnTypes type = UrnTypes.fromItem(urn);
        if (type != null) {
            return type.upgradeSlots();
        }
        return 0;
    }

    public static Color getClayColor(ItemStack stack) {
        return stack.getOrDefault(LsDataComponents.URN_CLAY_COLOR, DEFAULT_CLAY_COLOR);
    }

    public static void setClayColor(ItemStack stack, Color color) {
        stack.set(LsDataComponents.URN_CLAY_COLOR, color);
    }

    public static void setClayColor(ItemStack stack, int color) {
        setClayColor(stack, new Color(color));
    }

    public static Color getGemColor(ItemStack stack) {
        return stack.getOrDefault(LsDataComponents.URN_GEM_COLOR, DEFAULT_GEM_COLOR);
    }

    public static void setGemColor(ItemStack stack, Color color) {
        stack.set(LsDataComponents.URN_GEM_COLOR, color);
    }

    public static void setGemColor(ItemStack stack, int color) {
        setGemColor(stack, new Color(color));
    }

    /**
     * Adds as much of the stack as will fit to a placed urn. Shrinks the given stack by the amount added.
     *
     * @return True if anything was added
     */
    public static boolean tryAddItem(LoginarUrnBlockEntity urn, ItemStack item) {
        return insert(urn.getItems(), item) > 0;
    }

    /**
     * Adds as much of the stack as will fit to a list of urn slots. Fills matching stacks first, then empty slots.
     * Shrinks the given stack by the amount added.
     *
     * @return The number of items added
     */
    public static int insert(NonNullList<ItemStack> slots, ItemStack stack) {
        if (stack.isEmpty() || !canUrnStore(stack)) {
            return 0;
        }

        final int initialCount = stack.getCount();

        for (int i = 0; i < slots.size() && !stack.isEmpty(); ++i) {
            ItemStack stackInSlot = slots.get(i);
            if (ItemStack.isSameItemSameComponents(stack, stackInSlot)) {
                int amount = Math.min(stack.getCount(), stackInSlot.getMaxStackSize() - stackInSlot.getCount());
                if (amount > 0) {
                    stackInSlot.grow(amount);
                    stack.shrink(amount);
                }
            }
        }

        for (int i = 0; i < slots.size() && !stack.isEmpty(); ++i) {
            if (slots.get(i).isEmpty()) {
                slots.set(i, stack.split(stack.getMaxStackSize()));
            }
        }

        return initialCount - stack.getCount();
    }

    /**
     * Takes items that can stack with the template from a list of urn slots, emptying the smallest stacks first.
     *
     * @return The number of items taken, which is never more than max
     */
    public static int extract(NonNullList<ItemStack> slots, ItemStack template, int max) {
        if (template.isEmpty()) {
            return 0;
        }

        int taken = 0;
        while (taken < max) {
            ItemStack smallest = ItemStack.EMPTY;
            for (ItemStack stack : slots) {
                if (ItemStack.isSameItemSameComponents(template, stack) && (smallest.isEmpty() || stack.getCount() < smallest.getCount())) {
                    smallest = stack;
                }
            }
            if (smallest.isEmpty()) {
                break;
            }
            int amount = Math.min(max - taken, smallest.getCount());
            smallest.shrink(amount);
            taken += amount;
        }

        // Shrunken stacks are empty, but still hold on to their item
        slots.replaceAll(stack -> stack.isEmpty() ? ItemStack.EMPTY : stack);
        return taken;
    }

    public static boolean tryAddUpgrade(ItemStack urn, ItemStack upgrade) {
        var list = getUpgradesMutableCopy(urn);

        // First check we don't already have this upgrade
        for (ItemStack itemStack : list) {
            if (itemStack.is(upgrade.getItem())) {
                return false;
            }
        }

        for (int i = 0; i < list.size(); ++i) {
            if (list.get(i).isEmpty()) {
                list.set(i, upgrade);
                urn.set(LsDataComponents.URN_UPGRADES, ItemContainerContents.fromItems(list));
                return true;
            }
        }

        // No free slots
        return false;
    }

    private static ItemStack findFirstMatchingUrn(ServerPlayer player, Predicate<ItemStack> predicate) {
        // Offhand first
        if (predicate.test(player.getOffhandItem())) {
            return player.getOffhandItem();
        }

        // TODO: Curios support?

        // Other items last
        for (ItemStack stack : player.getInventory()) {
            if (predicate.test(stack)) {
                return stack;
            }
        }

        return ItemStack.EMPTY;
    }

    public static ItemStack selectSwapperUrnToOpen(ServerPlayer player) {
        return findFirstMatchingUrn(player, UrnHelper::isSwapperUrn);
    }

    private static boolean isSwapperUrn(ItemStack stack) {
        return UrnHelper.isUrn(stack) && UrnHelper.hasUpgrade(stack, LsItems.ITEM_SWAPPER_UPGRADE);
    }

    public static ItemStack selectBackpackUrnToOpen(ServerPlayer player) {
        return findFirstMatchingUrn(player, UrnHelper::isBackpackUrn);
    }

    private static boolean isBackpackUrn(ItemStack stack) {
        return UrnHelper.isUrn(stack) && UrnHelper.hasUpgrade(stack, LsItems.BACKPACK_UPGRADE);
    }

    public static ItemStack selectSupplierUrn(ServerPlayer player, ItemStack consumedItem) {
        return findFirstMatchingUrn(player, stack -> isSupplierUrnWithItem(stack, consumedItem));
    }

    private static boolean isSupplierUrnWithItem(ItemStack stack, ItemStack consumedItem) {
        return isUrn(stack) && hasUpgrade(stack, LsItems.SUPPLIER_UPGRADE) && containsSimilarItem(stack, consumedItem);
    }

    private static boolean containsSimilarItem(ItemStack stack, ItemStack consumedItem) {
        var contents = stack.getOrDefault(LsDataComponents.CONTAINED_ITEMS, ItemContainerContents.EMPTY);
        for (int i = 0; i < contents.getSlots(); ++i) {
            var stackInSlot = ItemStackUtil.getStack(contents, i);
            if (ItemStack.isSameItem(stackInSlot, consumedItem)) {
                return true;
            }
        }
        return false;
    }

    public static void loadAllItems(ValueInput input, String tagKey, NonNullList<ItemStack> items) {
        // Taken from ContainerHelper, but can specify the list name
        for (ItemStackWithSlot itemstackwithslot : input.listOrEmpty(tagKey, ItemStackWithSlot.CODEC)) {
            if (itemstackwithslot.isValidInContainer(items.size())) {
                items.set(itemstackwithslot.slot(), itemstackwithslot.stack());
            }
        }
    }

    public static void saveAllItems(ValueOutput output, String tagKey, NonNullList<ItemStack> items, boolean allowEmpty) {
        // Taken from ContainerHelper, but can specify the list name
        ValueOutput.TypedOutputList<ItemStackWithSlot> typedoutputlist = output.list(tagKey, ItemStackWithSlot.CODEC);

        for (int i = 0; i < items.size(); i++) {
            ItemStack itemstack = items.get(i);
            if (!itemstack.isEmpty()) {
                typedoutputlist.add(new ItemStackWithSlot(i, itemstack));
            }
        }

        if (typedoutputlist.isEmpty() && !allowEmpty) {
            output.discard(tagKey);
        }
    }
}
