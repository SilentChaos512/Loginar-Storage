package net.silentchaos512.loginar.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.silentchaos512.loginar.LoginarMod;
import net.silentchaos512.loginar.entity.FriendlyLoginar;
import net.silentchaos512.loginar.entity.Loginar;
import net.silentchaos512.loginar.entity.LoginarPersonality;

public class LoginarModel<T extends LivingEntity & Loginar> extends EntityModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(LoginarMod.getId("loginar"), "main");
	private static final PartPose BODY_POSE = PartPose.offset(0.0F, 24.0F, 0.0F);
	private static final PartPose TENTACLE_RIGHT_FRONT_POSE = PartPose.offset(-3.0F, -7.0F, -4.0F);
	private static final PartPose TENTACLE_RIGHT_MIDDLE_POSE = PartPose.offset(-4.0F, -7.0F, 0.0F);
	private static final PartPose TENTACLE_RIGHT_REAR_POSE = PartPose.offset(-3.0F, -7.0F, 4.0F);
	private static final PartPose TENTACLE_LEFT_FRONT_POSE = PartPose.offset(3.0F, -7.0F, -4.0F);
	private static final PartPose TENTACLE_LEFT_MIDDLE_POSE = PartPose.offset(4.0F, -7.0F, 0.0F);
	private static final PartPose TENTACLE_LEFT_REAR_POSE = PartPose.offset(3.0F, -7.0F, 4.0F);
	private static final PartPose ANTENNA_RIGHT_POSE = PartPose.offsetAndRotation(-2.0F, -20.0F, -3.5F, 0.0F, 0.5236F, 0.0F);
	private static final PartPose ANTENNA_LEFT_POSE = PartPose.offsetAndRotation(2.0F, -20.0F, -3.5F, 0.0F, -0.5236F, 0.0F);

	private static final float TUCKED_BODY_DROP = 5.0F;
	private static final float SPRAWLED_BODY_DROP = 4.0F;
	private static final float TUCKED_TENTACLE_ANGLE = 1.4F;
	private static final float SPRAWLED_TENTACLE_ANGLE = 1.25F;
	/** How far tucked and sprawler loginars hold their tentacles in or out while standing. */
	private static final float TENTACLE_HINT_LEAN = 0.15F;
	private static final float DROWSY_NOD_PERIOD = 160F;
	private static final float DROWSY_NOD_LENGTH = 40F;

	private final ModelPart body;
	private final ModelPart tentacleLeftFront;
	private final ModelPart tentacleRightFront;
	private final ModelPart tentacleLeftMiddle;
	private final ModelPart tentacleRightMiddle;
	private final ModelPart tentacleLeftRear;
	private final ModelPart tentacleRightRear;
	private final ModelPart antennaLeft;
	private final ModelPart antennaRight;

	public LoginarModel(ModelPart root) {
		this.body = root.getChild("body");
		this.tentacleLeftFront = body.getChild("tentacleLeftFront");
		this.tentacleRightFront = body.getChild("tentacleRightFront");
		this.tentacleLeftMiddle = body.getChild("tentacleLeftMiddle");
		this.tentacleRightMiddle = body.getChild("tentacleRightMiddle");
		this.tentacleLeftRear = body.getChild("tentacleLeftRear");
		this.tentacleRightRear = body.getChild("tentacleRightRear");
		this.antennaLeft = body.getChild("antennaLeft");
		this.antennaRight = body.getChild("antennaRight");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -18.0F, -6.0F, 12.0F, 10.0F, 12.0F, new CubeDeformation(0.0F))
				.texOffs(36, 0).addBox(-4.0F, -20.0F, -4.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.0F))
				.texOffs(0, 22).addBox(-6.5F, -9.0F, -6.5F, 13.0F, 2.0F, 13.0F, new CubeDeformation(0.0F)), BODY_POSE);

		PartDefinition tentacleRightFront = body.addOrReplaceChild("tentacleRightFront", CubeListBuilder.create().texOffs(24, 37).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), TENTACLE_RIGHT_FRONT_POSE);

		PartDefinition tentacleRightMiddle = body.addOrReplaceChild("tentacleRightMiddle", CubeListBuilder.create().texOffs(16, 37).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), TENTACLE_RIGHT_MIDDLE_POSE);

		PartDefinition tentacleRightRear = body.addOrReplaceChild("tentacleRightRear", CubeListBuilder.create().texOffs(8, 37).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), TENTACLE_RIGHT_REAR_POSE);

		PartDefinition tentacleLeftFront = body.addOrReplaceChild("tentacleLeftFront", CubeListBuilder.create().texOffs(0, 37).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), TENTACLE_LEFT_FRONT_POSE);

		PartDefinition tentacleLeftMiddle = body.addOrReplaceChild("tentacleLeftMiddle", CubeListBuilder.create().texOffs(0, 22).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), TENTACLE_LEFT_MIDDLE_POSE);

		PartDefinition tentacleLeftRear = body.addOrReplaceChild("tentacleLeftRear", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), TENTACLE_LEFT_REAR_POSE);

		PartDefinition antennaRight = body.addOrReplaceChild("antennaRight", CubeListBuilder.create().texOffs(68, -10).mirror().addBox(0.0F, -10.0F, -9.5F, 0.0F, 10.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(88, 0).addBox(-1.0F, -7.0F, -10.5F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), ANTENNA_RIGHT_POSE);

		PartDefinition antennaLeft = body.addOrReplaceChild("antennaLeft", CubeListBuilder.create().texOffs(68, -10).mirror().addBox(0.0F, -10.0F, -9.5F, 0.0F, 10.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(88, 0).addBox(-1.0F, -7.0F, -10.5F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), ANTENNA_LEFT_POSE);

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	/**
	 * Creates a mesh with the same parts and poses as the loginar, but with different cubes. Used for armor.
	 */
	static MeshDefinition createMeshDefinition(CubeListBuilder bodyCubes, CubeListBuilder tentacleCubes) {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition body = mesh.getRoot().addOrReplaceChild("body", bodyCubes, BODY_POSE);
		body.addOrReplaceChild("tentacleRightFront", tentacleCubes, TENTACLE_RIGHT_FRONT_POSE);
		body.addOrReplaceChild("tentacleRightMiddle", tentacleCubes, TENTACLE_RIGHT_MIDDLE_POSE);
		body.addOrReplaceChild("tentacleRightRear", tentacleCubes, TENTACLE_RIGHT_REAR_POSE);
		body.addOrReplaceChild("tentacleLeftFront", tentacleCubes, TENTACLE_LEFT_FRONT_POSE);
		body.addOrReplaceChild("tentacleLeftMiddle", tentacleCubes, TENTACLE_LEFT_MIDDLE_POSE);
		body.addOrReplaceChild("tentacleLeftRear", tentacleCubes, TENTACLE_LEFT_REAR_POSE);
		body.addOrReplaceChild("antennaRight", CubeListBuilder.create(), ANTENNA_RIGHT_POSE);
		body.addOrReplaceChild("antennaLeft", CubeListBuilder.create(), ANTENNA_LEFT_POSE);
		return mesh;
	}

	@Override
	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		// Sitting and personality poses move more than the walk animation sets, so start from the default pose
		this.body.resetPose();
		this.tentacleLeftFront.resetPose();
		this.tentacleRightFront.resetPose();
		this.tentacleLeftMiddle.resetPose();
		this.tentacleRightMiddle.resetPose();
		this.tentacleLeftRear.resetPose();
		this.tentacleRightRear.resetPose();
		this.antennaLeft.resetPose();
		this.antennaRight.resetPose();

		this.body.xRot = Mth.cos(limbSwing * 0.662f) * 0.25f * limbSwingAmount;
		float pi = (float) Math.PI;
		this.antennaLeft.yRot = -30 * pi / 180 + Mth.cos(ageInTicks / 4 + pi) * 0.15f;
		this.antennaRight.yRot = 30 * pi / 180 + Mth.cos(ageInTicks / 4) * 0.15f;
		this.tentacleRightRear.xRot = getLegRotation(limbSwing, limbSwingAmount, 0f);
		this.tentacleLeftRear.xRot = getLegRotation(limbSwing, limbSwingAmount, pi);
		this.tentacleRightMiddle.xRot = getLegRotation(limbSwing, limbSwingAmount, pi);
		this.tentacleLeftMiddle.xRot = getLegRotation(limbSwing, limbSwingAmount, 0f);
		this.tentacleRightFront.xRot = getLegRotation(limbSwing, limbSwingAmount, 0f);
		this.tentacleLeftFront.xRot = getLegRotation(limbSwing, limbSwingAmount, pi);

		if (entity instanceof FriendlyLoginar friendly) {
			// Armor layers only get setupAnim, so recover the partial tick from the age
			float partialTicks = ageInTicks - entity.tickCount;
			float sit = friendly.getSitAmount(partialTicks);
			LoginarPersonality personality = friendly.getPersonality();
			setupPersonalityHints(personality, ageInTicks, 1f - sit);
			if (sit > 0f) {
				setupSitAnim(personality, ageInTicks, sit);
			}
		}
	}

	private static float getLegRotation(float limbSwing, float limbSwingAmount, float offset) {
		return Mth.cos(limbSwing * 1.5f + offset) * 0.7f * limbSwingAmount;
	}

	/**
	 * Small standing tells that hint at how the loginar will sit once tamed. Faded out as it sits down.
	 */
	private void setupPersonalityHints(LoginarPersonality personality, float ageInTicks, float standing) {
		switch (personality) {
			case TUCKED -> leanTentacles(-TENTACLE_HINT_LEAN * standing);
			case SPRAWLER -> leanTentacles(TENTACLE_HINT_LEAN * standing);
			case DROWSY -> {
				// Slower, lazier antenna sway, slightly drooped
				float pi = (float) Math.PI;
				float sway = Mth.cos(ageInTicks / 8) * 0.12f;
				this.antennaLeft.yRot = Mth.lerp(standing, this.antennaLeft.yRot, -30 * pi / 180 - sway);
				this.antennaRight.yRot = Mth.lerp(standing, this.antennaRight.yRot, 30 * pi / 180 + sway);
				this.antennaLeft.xRot += 0.12f * standing;
				this.antennaRight.xRot += 0.12f * standing;
			}
		}
	}

	/**
	 * Tilts every tentacle away from (positive) or toward (negative) the body's center, without changing their walk
	 * swing.
	 */
	private void leanTentacles(float lean) {
		leanTentacle(this.tentacleRightFront, TENTACLE_RIGHT_FRONT_POSE, lean);
		leanTentacle(this.tentacleRightMiddle, TENTACLE_RIGHT_MIDDLE_POSE, lean);
		leanTentacle(this.tentacleRightRear, TENTACLE_RIGHT_REAR_POSE, lean);
		leanTentacle(this.tentacleLeftFront, TENTACLE_LEFT_FRONT_POSE, lean);
		leanTentacle(this.tentacleLeftMiddle, TENTACLE_LEFT_MIDDLE_POSE, lean);
		leanTentacle(this.tentacleLeftRear, TENTACLE_LEFT_REAR_POSE, lean);
	}

	private static void leanTentacle(ModelPart tentacle, PartPose pose, float lean) {
		float length = Mth.sqrt(pose.x * pose.x + pose.z * pose.z);
		// Positive xRot swings the tip toward +z, positive zRot toward -x
		tentacle.xRot += lean * pose.z / length;
		tentacle.zRot -= lean * pose.x / length;
	}

	private void setupSitAnim(LoginarPersonality personality, float ageInTicks, float sit) {
		boolean sprawled = personality == LoginarPersonality.SPRAWLER;
		// Tucked tentacles fold flatter, so the body can sit lower
		float drop = sprawled ? SPRAWLED_BODY_DROP : TUCKED_BODY_DROP;
		float tentacleAngle = sprawled ? SPRAWLED_TENTACLE_ANGLE : TUCKED_TENTACLE_ANGLE;

		// Babies are scaled when rendered, so the same drop works for them
		this.body.y += drop * sit;
		this.body.xRot *= 1f - sit;

		poseSittingTentacle(this.tentacleRightFront, TENTACLE_RIGHT_FRONT_POSE, sprawled, tentacleAngle, sit, ageInTicks, 0f);
		poseSittingTentacle(this.tentacleRightMiddle, TENTACLE_RIGHT_MIDDLE_POSE, sprawled, tentacleAngle, sit, ageInTicks, 1f);
		poseSittingTentacle(this.tentacleRightRear, TENTACLE_RIGHT_REAR_POSE, sprawled, tentacleAngle, sit, ageInTicks, 2f);
		poseSittingTentacle(this.tentacleLeftFront, TENTACLE_LEFT_FRONT_POSE, sprawled, tentacleAngle, sit, ageInTicks, 3f);
		poseSittingTentacle(this.tentacleLeftMiddle, TENTACLE_LEFT_MIDDLE_POSE, sprawled, tentacleAngle, sit, ageInTicks, 4f);
		poseSittingTentacle(this.tentacleLeftRear, TENTACLE_LEFT_REAR_POSE, sprawled, tentacleAngle, sit, ageInTicks, 5f);

		if (personality == LoginarPersonality.DROWSY) {
			setupDrowsyAnim(ageInTicks, sit);
		}
	}

	/**
	 * Swings a tentacle out from (sprawled) or in under (tucked) the body, with a slow idle curl.
	 */
	private static void poseSittingTentacle(ModelPart tentacle, PartPose pose, boolean outward, float angle, float sit, float ageInTicks, float phase) {
		// Face the tentacle along the line from the body's center to its root, then lift it with xRot
		float direction = (float) Mth.atan2(pose.x, pose.z);
		tentacle.yRot = outward ? direction : direction + (float) Math.PI;
		// The sitting pose aims with yRot and xRot, so fade out any zRot left over from the standing lean
		tentacle.zRot *= 1f - sit;
		float curl = Mth.sin(ageInTicks * 0.08f + phase * 1.1f) * 0.06f;
		tentacle.xRot = Mth.lerp(sit, tentacle.xRot, angle + curl);
	}

	/**
	 * Drooping antennae that sway slowly, and a sleepy nod every {@link #DROWSY_NOD_PERIOD} ticks.
	 */
	private void setupDrowsyAnim(float ageInTicks, float sit) {
		float pi = (float) Math.PI;
		float nodTime = ageInTicks % DROWSY_NOD_PERIOD - (DROWSY_NOD_PERIOD - DROWSY_NOD_LENGTH);
		float nod = nodTime > 0f ? Mth.square(Mth.sin(pi * nodTime / DROWSY_NOD_LENGTH)) : 0f;

		this.body.xRot += 0.12f * nod * sit;
		float droop = (0.45f + 0.3f * nod) * sit;
		this.antennaLeft.xRot += droop;
		this.antennaRight.xRot += droop;
		float sway = Mth.cos(ageInTicks / 12) * 0.06f;
		this.antennaLeft.yRot = Mth.lerp(sit, this.antennaLeft.yRot, -30 * pi / 180 - sway);
		this.antennaRight.yRot = Mth.lerp(sit, this.antennaRight.yRot, 30 * pi / 180 + sway);
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int i, int i1, int i2) {
		if (this.young) {
			poseStack.pushPose();
			poseStack.scale(0.5f, 0.5f, 0.5f);
			poseStack.translate(0.0f, 1.5f, 0.0f);
			body.render(poseStack, vertexConsumer, i, i1, i2);
			poseStack.popPose();
		} else {
            body.render(poseStack, vertexConsumer, i, i1, i2);
        }
	}
}