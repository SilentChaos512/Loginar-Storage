package net.silentchaos512.loginar.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;

import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * Copy of vanilla's {@code BabyModelTransform}, which was removed in 26.4 when vanilla switched to dedicated baby
 * models.
 */
public record LoginarBabyModelTransform(
        boolean scaleHead, float babyYHeadOffset, float babyZHeadOffset, float babyHeadScale, float babyBodyScale, float bodyYOffset, Set<String> headParts
) implements MeshTransformer {
    @Override
    public MeshDefinition apply(MeshDefinition mesh) {
        float headScale = this.scaleHead ? 1.5F / this.babyHeadScale : 1.0F;
        float bodyScale = 1.0F / this.babyBodyScale;
        UnaryOperator<PartPose> headTransform = p -> p.translated(0.0F, this.babyYHeadOffset, this.babyZHeadOffset).scaled(headScale);
        UnaryOperator<PartPose> bodyTransform = p -> p.translated(0.0F, this.bodyYOffset, 0.0F).scaled(bodyScale);
        MeshDefinition babyMesh = new MeshDefinition();

        for (Map.Entry<String, PartDefinition> entry : mesh.getRoot().getChildren()) {
            String name = entry.getKey();
            PartDefinition part = entry.getValue();
            babyMesh.getRoot().addOrReplaceChild(name, part.transformed(this.headParts.contains(name) ? headTransform : bodyTransform));
        }

        return babyMesh;
    }
}
