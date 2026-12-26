package net.silentchaos512.loginar.client.setup;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.block.urn.LoginarUrnBackpackScreen;
import net.silentchaos512.loginar.block.urn.LoginarUrnScreen;
import net.silentchaos512.loginar.block.urn.LoginarUrnSwapperScreen;
import net.silentchaos512.loginar.client.CarriedUrnsScreen;
import net.silentchaos512.loginar.client.color.item.NextPotionInPouch;
import net.silentchaos512.loginar.client.color.item.UrnClayColor;
import net.silentchaos512.loginar.client.color.item.UrnGemColor;
import net.silentchaos512.loginar.client.renderer.FriendlyLoginarRenderer;
import net.silentchaos512.loginar.client.renderer.LoginarRenderer;
import net.silentchaos512.loginar.client.renderer.item.properties.ContainsItems;
import net.silentchaos512.loginar.item.container.ContainerItemScreen;
import net.silentchaos512.loginar.setup.LsEntityTypes;
import net.silentchaos512.loginar.setup.LsMenuTypes;

/**
 * Client-only registries. As of 26.4, menu screens, entity renderers, item tint sources, and item model properties are
 * registered through client registries instead of events.
 */
public final class LsClientRegistries {
    public static final DependentDeferredRegister.MenuScreen MENU_SCREENS = DependentDeferredRegister.createMenuScreens(LoginarMod.MOD_ID);
    public static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS = DependentDeferredRegister.createEntityRenderers(LoginarMod.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends ItemTintSource>> ITEM_TINT_SOURCES = DeferredRegister.create(ClientRegistries.ITEM_TINT_SOURCE_TYPE, LoginarMod.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends ConditionalItemModelProperty>> CONDITIONAL_ITEM_MODEL_PROPERTIES = DeferredRegister.create(ClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, LoginarMod.MOD_ID);

    static {
        MENU_SCREENS.registerScreen(LsMenuTypes.LOGINAR_URN, LoginarUrnScreen::new);
        MENU_SCREENS.registerScreen(LsMenuTypes.LOGINAR_URN_BACKPACK, LoginarUrnBackpackScreen::new);
        MENU_SCREENS.registerScreen(LsMenuTypes.LOGINAR_URN_SWAPPER, LoginarUrnSwapperScreen::new);
        MENU_SCREENS.registerScreen(LsMenuTypes.CARRIED_URNS, CarriedUrnsScreen::new);
        MENU_SCREENS.registerScreen(LsMenuTypes.LUNCH_BOX, ContainerItemScreen::new);
        MENU_SCREENS.registerScreen(LsMenuTypes.POTION_POUCH, ContainerItemScreen::new);
        MENU_SCREENS.registerScreen(LsMenuTypes.GEM_BAG, ContainerItemScreen::new);
        MENU_SCREENS.registerScreen(LsMenuTypes.FLOWER_BASKET, ContainerItemScreen::new);
        MENU_SCREENS.registerScreen(LsMenuTypes.ORE_CRATE, ContainerItemScreen::new);
        MENU_SCREENS.registerScreen(LsMenuTypes.SEED_BAG, ContainerItemScreen::new);
        MENU_SCREENS.registerScreen(LsMenuTypes.WOOD_RACK, ContainerItemScreen::new);

        ENTITY_RENDERERS.registerRenderer(LsEntityTypes.LOGINAR, LoginarRenderer::new);
        ENTITY_RENDERERS.registerRenderer(LsEntityTypes.FRIENDLY_LOGINAR, FriendlyLoginarRenderer::new);

        ITEM_TINT_SOURCES.register("urn_clay_color", () -> UrnClayColor.CODEC);
        ITEM_TINT_SOURCES.register("urn_gem_color", () -> UrnGemColor.CODEC);
        ITEM_TINT_SOURCES.register("next_potion_in_pouch", () -> NextPotionInPouch.CODEC);

        CONDITIONAL_ITEM_MODEL_PROPERTIES.register("contains_items", () -> ContainsItems.CODEC);
    }

    private LsClientRegistries() {}

    public static void register(IEventBus modEventBus) {
        MENU_SCREENS.register(modEventBus);
        ENTITY_RENDERERS.register(modEventBus);
        ITEM_TINT_SOURCES.register(modEventBus);
        CONDITIONAL_ITEM_MODEL_PROPERTIES.register(modEventBus);
    }
}
