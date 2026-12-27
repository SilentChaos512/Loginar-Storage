package net.silentchaos512.loginar.entity;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.loginar.block.urn.LoginarUrnBackpackMenu;

/**
 * The contents of one urn carried by a friendly loginar. Only used on the server. Clients see an ordinary
 * {@link LoginarUrnBackpackMenu}, since it has the same menu type.
 */
public class CarriedUrnMenu extends LoginarUrnBackpackMenu {
    private final FriendlyLoginar loginar;
    private final ItemStack urn;
    private final int carriedSlot;

    public CarriedUrnMenu(int containerId, Inventory playerInventory, FriendlyLoginar loginar, int carriedSlot) {
        super(containerId, playerInventory, loginar.getCarriedUrns().getItem(carriedSlot));
        this.loginar = loginar;
        this.urn = loginar.getCarriedUrns().getItem(carriedSlot);
        this.carriedSlot = carriedSlot;
    }

    public boolean isFor(FriendlyLoginar loginar) {
        return this.loginar == loginar;
    }

    @Override
    public boolean stillValid(Player player) {
        // As with the backpack, this must be the exact stack being edited, or items would be lost
        return this.loginar.canAccessUrns(player)
                && !this.urn.isEmpty()
                && this.loginar.getCarriedUrns().getItem(this.carriedSlot) == this.urn;
    }
}
