package net.silentchaos512.loginar.util;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Wraps a {@link MenuProvider} and writes extra data for the client-side menu constructor. Replaces the removed
 * {@code Player#openMenu(MenuProvider, Consumer<RegistryFriendlyByteBuf>)} overload.
 */
public record ExtraDataMenuProvider(MenuProvider delegate, Consumer<RegistryFriendlyByteBuf> extraData) implements MenuProvider {
    @Override
    public Component getDisplayName() {
        return this.delegate.getDisplayName();
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return this.delegate.createMenu(containerId, inventory, player);
    }

    @Override
    public boolean shouldTriggerClientSideContainerClosingOnOpen() {
        return this.delegate.shouldTriggerClientSideContainerClosingOnOpen();
    }

    @Override
    public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
        this.extraData.accept(buffer);
    }
}
