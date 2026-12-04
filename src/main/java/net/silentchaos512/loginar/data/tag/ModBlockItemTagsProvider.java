package net.silentchaos512.loginar.data.tag;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTagId;
import net.silentchaos512.lib.data.tag.LibBlockItemTagsProvider;
import net.silentchaos512.loginar.setup.LsBlocks;
import net.silentchaos512.loginar.setup.LsTags;

import java.util.function.Function;

public class ModBlockItemTagsProvider extends LibBlockItemTagsProvider {
    public static final BlockItemTagId URNS = new BlockItemTagId(LsTags.Blocks.URNS, LsTags.Items.URNS);

    public ModBlockItemTagsProvider(Function<BlockItemTagId, CombinedAppender> tagSupplier) {
        super(tagSupplier);
    }

    @Override
    public void run() {
        tag(URNS).addAll(LsBlocks.getUrns().stream().map(block -> {
            var blockKey = BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
            return new BlockItemId(blockKey, ResourceKey.create(Registries.ITEM, blockKey.identifier()));
        }));
    }
}
