package net.silentchaos512.loginar.data;

import net.minecraft.data.DataGenerator;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.silentchaos512.lib.util.NameUtils;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.block.LoginarNestBlock;
import net.silentchaos512.loginar.block.urn.LoginarUrnBlock;
import net.silentchaos512.loginar.setup.LsBlocks;

public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(DataGenerator gen, ExistingFileHelper exFileHelper) {
        super(gen.getPackOutput(), LoginarMod.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        for (LoginarUrnBlock block : LsBlocks.getUrns()) {
            simpleBlock(block, models()
                    .getExistingFile(modLoc("block/" + NameUtils.fromBlock(block).getPath()))
            );
        }

        simpleBlock(LsBlocks.LOGINAR_EGG.get(), models()
                .getExistingFile(modLoc("block/loginar_egg"))
        );

        getVariantBuilder(LsBlocks.LOGINAR_NEST.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                        .modelFile(models().getExistingFile(modLoc("block/loginar_nest_" + state.getValue(LoginarNestBlock.EGGS))))
                        .build(),
                LoginarNestBlock.ORPHANED
        );

        simpleBlock(LsBlocks.FIRE_FLOWER.get(), models()
                .cross("fire_flower", modLoc("block/fire_flower"))
                .renderType("cutout")
        );
        simpleBlock(LsBlocks.POTTED_FIRE_FLOWER.get(), models()
                .withExistingParent("potted_fire_flower", mcLoc("block/flower_pot_cross"))
                .texture("plant", modLoc("block/fire_flower"))
                .renderType("cutout")
        );
    }
}
