package net.silentchaos512.loginar.data.client;

import net.minecraft.client.data.models.ItemModelOutput;
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.resources.Identifier;
import net.silentchaos512.lib.data.client.LibBlockModelGenerators;
import net.silentchaos512.lib.util.NameUtils;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.block.LoginarNestBlock;
import net.silentchaos512.loginar.block.urn.LoginarUrnBlock;
import net.silentchaos512.loginar.setup.LsBlocks;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class ModBlockModelGenerator extends LibBlockModelGenerators {
    public ModBlockModelGenerator(Consumer<BlockModelDefinitionGenerator> blockStateOutput, ItemModelOutput itemModelOutput, BiConsumer<Identifier, ModelInstance> modelOutput) {
        super(blockStateOutput, itemModelOutput, modelOutput);
    }

    @Override
    public void run() {
        for (LoginarUrnBlock block : LsBlocks.getUrns()) {
            this.blockStateOutput.accept(
                    createSimpleBlock(block, plainVariant(id("block/" + NameUtils.fromBlock(block).getPath())))
            );
        }

        this.blockStateOutput.accept(
                createSimpleBlock(LsBlocks.LOGINAR_EGG.get(), plainVariant(id("block/loginar_egg")))
        );

        this.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(LsBlocks.LOGINAR_NEST.get()).with(
                        PropertyDispatch.initial(LoginarNestBlock.EGGS)
                                .generate(eggs -> plainVariant(id("block/loginar_nest_" + eggs)))
                )
        );

        createPlantCutoutWithDefaultItem(LsBlocks.FIRE_FLOWER.get(), LsBlocks.POTTED_FIRE_FLOWER.get());
    }

    private static Identifier id(String path) {
        return LoginarMod.getId(path);
    }
}
