package net.silentchaos512.loginar.setup;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.block.LoginarEggBlock;
import net.silentchaos512.loginar.block.LoginarNestBlock;
import net.silentchaos512.loginar.block.urn.LoginarUrnBlock;
import net.silentchaos512.loginar.block.urn.LoginarUrnBlockItem;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class LsBlocks {
    public static final DeferredRegister.Blocks REGISTER = DeferredRegister.createBlocks(LoginarMod.MOD_ID);

    public static final DeferredBlock<LoginarUrnBlock> TINY_LOGINAR_URN = registerUrn(UrnTypes.TINY);
    public static final DeferredBlock<LoginarUrnBlock> SMALL_LOGINAR_URN = registerUrn(UrnTypes.SMALL);
    public static final DeferredBlock<LoginarUrnBlock> MEDIUM_LOGINAR_URN = registerUrn(UrnTypes.MEDIUM);
    public static final DeferredBlock<LoginarUrnBlock> LARGE_LOGINAR_URN = registerUrn(UrnTypes.LARGE);
    public static final DeferredBlock<LoginarUrnBlock> HUGE_LOGINAR_URN = registerUrn(UrnTypes.HUGE);
    public static final DeferredBlock<LoginarUrnBlock> SUPER_LOGINAR_URN = registerUrn(UrnTypes.SUPER);

    public static final DeferredBlock<LoginarEggBlock> LOGINAR_EGG = register(
            "loginar_egg",
            () -> new LoginarEggBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_CYAN)
                            .forceSolidOn()
                            .strength(0.5F)
                            .sound(SoundType.METAL)
                            .randomTicks()
                            .noOcclusion()
                            .pushReaction(PushReaction.DESTROY)
            )
    );

    public static final DeferredBlock<LoginarNestBlock> LOGINAR_NEST = registerNoItem(
            "loginar_nest",
            () -> new LoginarNestBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.NETHER)
                            .strength(0.5F)
                            .sound(SoundType.STONE)
                            .randomTicks()
                            .noOcclusion()
                            .pushReaction(PushReaction.DESTROY)
            )
    );

    public static final DeferredBlock<FlowerBlock> FIRE_FLOWER = register(
            "fire_flower",
            () -> new FlowerBlock(MobEffects.FIRE_RESISTANCE, 12f,
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.PLANT)
                            .sound(SoundType.GRASS)
                            .instabreak()
                            .noCollission()
                            .pushReaction(PushReaction.DESTROY)
            )
    );
    public static final DeferredBlock<FlowerPotBlock> POTTED_FIRE_FLOWER = registerNoItem(
            "potted_fire_flower",
            () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, FIRE_FLOWER,
                    BlockBehaviour.Properties.of()
                            .instabreak()
                            .noOcclusion()
                            .pushReaction(PushReaction.DESTROY)
            )
    );

    public static Collection<LoginarUrnBlock> getUrns() {
        return REGISTER.getEntries().stream()
                .map(DeferredHolder::get)
                .filter(b -> b instanceof LoginarUrnBlock)
                .map(b -> (LoginarUrnBlock) b)
                .collect(Collectors.toList());
    }

    private static <T extends Block> DeferredBlock<T> registerNoItem(String name, Supplier<T> block) {
        return REGISTER.register(name, block);
    }

    private static <T extends Block> DeferredBlock<T> register(String name, Supplier<T> block) {
        return register(name, block, LsBlocks::defaultItem);
    }

    private static <T extends Block> DeferredBlock<T> register(String name, Supplier<T> block, Function<DeferredBlock<T>, Supplier<? extends BlockItem>> item) {
        DeferredBlock<T> ret = registerNoItem(name, block);
        LsItems.register(name, item.apply(ret));
        return ret;
    }

    private static <T extends Block> Supplier<BlockItem> defaultItem(DeferredBlock<T> block) {
        return () -> new BlockItem(block.get(), new Item.Properties());
    }

    private static DeferredBlock<LoginarUrnBlock> registerUrn(UrnTypes type) {
        return register(type.name().toLowerCase(Locale.ROOT) + "_loginar_urn",
                () -> new LoginarUrnBlock(type, urnProps()),
                block -> () -> new LoginarUrnBlockItem(block.get(),
                        new Item.Properties()
                                .stacksTo(1)
                )
        );
    }

    @NotNull
    private static BlockBehaviour.Properties urnProps() {
        return BlockBehaviour.Properties.of()
                .strength(2f)
                .noOcclusion()
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false)
                .pushReaction(PushReaction.DESTROY);
    }
}
