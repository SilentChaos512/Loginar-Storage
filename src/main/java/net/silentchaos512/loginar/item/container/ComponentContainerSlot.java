package net.silentchaos512.loginar.item.container;

import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.Slot;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.world.inventory.StackCopySlot;
import net.silentchaos512.loginar.util.ItemStackUtil;

/**
 * A menu slot backed by an {@link ItemContainerContents} data component on an item stack. Replaces NeoForge's removed
 * {@code ComponentItemHandler} + {@code ItemHandlerCopySlot} combination.
 */
public class ComponentContainerSlot extends StackCopySlot {
    private final ItemStack holder;
    private final DataComponentType<ItemContainerContents> component;
    private final int containerSize;
    private final int index;

    public ComponentContainerSlot(ItemStack holder, DataComponentType<ItemContainerContents> component, int containerSize, int index, int x, int y) {
        super(index, x, y, Slot.Section.CONTAINER);
        this.holder = holder;
        this.component = component;
        this.containerSize = containerSize;
        this.index = index;
    }

    private ItemContainerContents contents() {
        return this.holder.getOrDefault(this.component, ItemContainerContents.EMPTY);
    }

    @Override
    protected ItemStack getStackCopy() {
        return ItemStackUtil.getStack(contents(), this.index);
    }

    @Override
    protected void setStackCopy(ItemStack stack) {
        NonNullList<ItemStack> items = ItemStackUtil.createMutableCopyOfList(contents(), this.containerSize);
        items.set(this.index, stack);
        this.holder.set(this.component, ItemContainerContents.fromItems(items));
    }
}
