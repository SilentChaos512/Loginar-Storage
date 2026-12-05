package net.silentchaos512.loginar.util;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.List;

public class ItemStackUtil {
    public static NonNullList<ItemStack> createMutableCopyOfList(List<ItemStack> list, int size) {
        NonNullList<ItemStack> ret = NonNullList.withSize(size, ItemStack.EMPTY);
        for (int i = 0; i < list.size() && i < size; ++i) {
            ret.set(i, list.get(i));
        }
        return ret;
    }

    public static NonNullList<ItemStack> createMutableCopyOfList(ItemContainerContents contents, int size) {
        NonNullList<ItemStack> ret = NonNullList.withSize(size, ItemStack.EMPTY);
        for (int i = 0; i < contents.getSlots() && i < size; ++i) {
            ret.set(i, getStack(contents, i));
        }
        return ret;
    }

    /**
     * Gets a copy of the stack in the given slot, or {@link ItemStack#EMPTY} if the slot is empty or out of range.
     */
    public static ItemStack getStack(ItemContainerContents contents, int slot) {
        if (slot < 0 || slot >= contents.getSlots()) {
            return ItemStack.EMPTY;
        }
        return contents.getTemplateInSlot(slot).map(ItemStackTemplate::create).orElse(ItemStack.EMPTY);
    }
}
