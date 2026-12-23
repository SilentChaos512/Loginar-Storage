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
import net.silentchaos512.loginar.entity.LoginarAnimationTracker;
import net.silentchaos512.loginar.entity.LoginarAntennaState;
import net.silentchaos512.loginar.entity.LoginarAttackPhase;
import net.silentchaos512.loginar.entity.LoginarPersonality;
import org.jetbrains.annotations.Nullable;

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
	/** How far the tentacles reach below their roots. */
	private static final float TENTACLE_LENGTH = 7.0F;
	/** How many pixels a nest guardian stands taller. */
	private static final float GUARD_RISE = 1.0F;
	private static final float ENRAGED_BURST_PERIOD = 24F;
	private static final float ENRAGED_BURST_LENGTH = 8F;
	/** How far fleeing loginars tilt their backward-facing antennae down. */
	private static final float FLEE_ANTENNA_TILT = 0.3F;
	/** Front tentacles raised forward and up, ready to shoot. */
	private static final float THREAT_TENTACLE_ANGLE = -1.9F;
	/** Ticks the fireball wind-up lasts. Must match {@code WildLoginarFireballAttackGoal}. */
	private static final float THREAT_CHARGE_TICKS = 60F;
	/** Front tentacles curled up toward the body. */
	private static final float EAT_TENTACLE_ANGLE = -2.3F;
	/** Front tentacles held up and forward, asking for food. */
	private static final float BEG_TENTACLE_ANGLE = -1.4F;
	/** How far a begging loginar tips back to look up at the player. */
	private static final float BEG_LOOK_UP = 0.15F;
	/** How far tucked and sprawler loginars hold their tentacles in or out while standing. */
	private static final float TENTACLE_HINT_LEAN = 0.08F;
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
	private final AnimState animState = new AnimState();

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
		// Animations move more than the walk animation sets, so start from the default pose
		resetPart(this.body);
		resetPart(this.tentacleLeftFront);
		resetPart(this.tentacleRightFront);
		resetPart(this.tentacleLeftMiddle);
		resetPart(this.tentacleRightMiddle);
		resetPart(this.tentacleLeftRear);
		resetPart(this.tentacleRightRear);
		resetPart(this.antennaLeft);
		resetPart(this.antennaRight);

		// Armor layers only get setupAnim, so recover the partial tick from the age
		AnimState state = this.animState;
		state.extract(entity, limbSwing, limbSwingAmount, ageInTicks, ageInTicks - entity.tickCount);

		boolean fleeing = state.antennaState == LoginarAntennaState.FLEEING;
		// Scared loginars scurry with quick, short steps. Boots on water skim with short steps too.
		float legSpeed = fleeing ? 1.6f : 1f;
		float legSwing = fleeing || state.walkingOnWater ? 0.6f : 1f;

		this.body.xRot = Mth.cos(state.walkAnimationPos * 0.662f) * 0.25f * state.walkAnimationSpeed;
		float pi = (float) Math.PI;
		this.antennaLeft.yRot = -30 * pi / 180 + Mth.cos(state.ageInTicks / 4 + pi) * 0.15f;
		this.antennaRight.yRot = 30 * pi / 180 + Mth.cos(state.ageInTicks / 4) * 0.15f;
		this.tentacleRightRear.xRot = getLegRotation(state, 0f, legSpeed, legSwing);
		this.tentacleLeftRear.xRot = getLegRotation(state, pi, legSpeed, legSwing);
		this.tentacleRightMiddle.xRot = getLegRotation(state, pi, legSpeed, legSwing);
		this.tentacleLeftMiddle.xRot = getLegRotation(state, 0f, legSpeed, legSwing);
		this.tentacleRightFront.xRot = getLegRotation(state, 0f, legSpeed, legSwing);
		this.tentacleLeftFront.xRot = getLegRotation(state, pi, legSpeed, legSwing);

		if (state.personality != null) {
			setupPersonalityHints(state, 1f - state.sitAmount);
		}
		switch (state.antennaState) {
			case GUARDING -> setupGuardingAnim(state);
			case ENRAGED -> setupEnragedAnim(state);
			case FRIENDLY_HURT -> setupLimpAnim(state);
			default -> {}
		}
		if (state.fleeAmount > 0f) {
			setupFleeingAnim(state.fleeAmount);
		}
		if (state.walkingOnWater) {
			setupWaterWalkAnim(state);
		}
		if (state.rainFlinch > 0f) {
			setupRainFlinchAnim(state.rainFlinch);
		}
		if (state.threatRaise > 0f) {
			setupThreatAnim(state);
		}
		if (state.begAmount > 0f) {
			setupBegAnim(state);
		}
		if (state.eatProgress >= 0f) {
			setupEatAnim(state);
		}
		if (state.tameReactionProgress >= 0f) {
			setupTameReactionAnim(state);
		}
		// Last, so sitting settles every other pose
		if (state.sitAmount > 0f) {
			setupSitAnim(state, state.sitAmount);
			if (state.begAmount > 0f) {
				// Sitting flattens the body's tilt, so look up again. The tentacles stay folded.
				this.body.xRot -= BEG_LOOK_UP * smoothstep(state.begAmount) * state.sitAmount;
			}
		}
	}

	private static void resetPart(ModelPart part) {
		part.resetPose();
		part.xScale = 1f;
		part.yScale = 1f;
		part.zScale = 1f;
	}

	private float getLegRotation(AnimState state, float offset, float speed, float swing) {
		return Mth.cos(state.walkAnimationPos * 1.5f * speed + offset) * 0.7f * swing * state.walkAnimationSpeed;
	}

	/**
	 * Moves the body up (negative) or down (positive) by a number of pixels. Scaled by the body, so the offset matches
	 * for babies, whose parts are scaled up.
	 */
	private void moveBodyDown(float pixels) {
		this.body.y += pixels * this.body.yScale;
	}

	private static float smoothstep(float t) {
		return t * t * (3f - 2f * t);
	}

	/**
	 * Standing tall on watch, with the antennae sweeping slowly back and forth together.
	 */
	private void setupGuardingAnim(AnimState state) {
		moveBodyDown(-GUARD_RISE);
		// Stretch the tentacles so they still reach the ground
		float stretch = 1f + GUARD_RISE / TENTACLE_LENGTH;
		this.tentacleRightFront.yScale *= stretch;
		this.tentacleRightMiddle.yScale *= stretch;
		this.tentacleRightRear.yScale *= stretch;
		this.tentacleLeftFront.yScale *= stretch;
		this.tentacleLeftMiddle.yScale *= stretch;
		this.tentacleLeftRear.yScale *= stretch;
		float sweep = Mth.sin(state.ageInTicks / 25) * 0.35f;
		this.antennaLeft.yRot += sweep;
		this.antennaRight.yRot += sweep;
	}

	/**
	 * Tentacles flared wide, and the body shaking with rage in short bursts.
	 */
	private void setupEnragedAnim(AnimState state) {
		leanTentacles(0.35f);
		float burstTime = state.ageInTicks % ENRAGED_BURST_PERIOD;
		if (burstTime < ENRAGED_BURST_LENGTH) {
			float burst = Mth.sin((float) Math.PI * burstTime / ENRAGED_BURST_LENGTH);
			this.body.zRot += Mth.sin(state.ageInTicks * 2.8f) * 0.06f * burst;
			this.body.yRot += Mth.cos(state.ageInTicks * 3.3f) * 0.05f * burst;
		}
	}

	/**
	 * Antennae turned around to point backward, tilted back a little. The quick, short steps are in the walk animation.
	 */
	private void setupFleeingAnim(float flee) {
		float amount = smoothstep(flee);
		// Turn the opposite ways, so the antennae swing out to the sides instead of through each other
		var yRotationAmount = (float) Math.PI * 0.6f * amount;
		this.antennaLeft.yRot -= yRotationAmount;
		this.antennaRight.yRot += yRotationAmount;
		// Applied before the turn, so this tilts the tips back and down
		this.antennaLeft.xRot += FLEE_ANTENNA_TILT * amount;
		this.antennaRight.xRot += FLEE_ANTENNA_TILT * amount;
	}

	/**
	 * A badly hurt loginar drags its right rear tentacle and hobbles, with drooping antennae.
	 */
	private void setupLimpAnim(AnimState state) {
		// Trails behind, barely swinging
		this.tentacleRightRear.xRot = 0.55f + this.tentacleRightRear.xRot * 0.3f;
		// Dip toward the dragged side once per stride
		float hobble = Math.max(0f, Mth.cos(state.walkAnimationPos * 1.5f)) * 0.1f * state.walkAnimationSpeed;
		this.body.zRot -= hobble;
		this.antennaLeft.xRot += 0.2f;
		this.antennaRight.xRot += 0.2f;
	}

	/**
	 * Tentacles splayed wide to skim the water, and a gentle bob.
	 */
	private void setupWaterWalkAnim(AnimState state) {
		leanTentacles(0.3f);
		moveBodyDown(Mth.sin(state.ageInTicks * 0.15f) * 0.3f);
	}

	/**
	 * Hunched low against the rain, with tentacles drawn in and antennae folded back.
	 */
	private void setupRainFlinchAnim(float flinch) {
		moveBodyDown(2f * flinch);
		leanTentacles(-0.2f * flinch);
		this.antennaLeft.xRot -= 0.7f * flinch;
		this.antennaRight.xRot -= 0.7f * flinch;
		this.antennaLeft.yRot *= 1f - 0.5f * flinch;
		this.antennaRight.yRot *= 1f - 0.5f * flinch;
	}

	/**
	 * Telegraphs the fireball attack. The front tentacles rise and tremble while charging, then jab forward with each
	 * shot, and lower again during the cooldown.
	 */
	private void setupThreatAnim(AnimState state) {
		float raise = smoothstep(state.threatRaise);
		float target = THREAT_TENTACLE_ANGLE;
		float lunge = 0f;
		if (state.attackPhase == LoginarAttackPhase.CHARGING) {
			// Trembles harder as the shot gets closer
			float charge = Math.min(state.attackPhaseTicks / THREAT_CHARGE_TICKS, 1f);
			target += Mth.sin(state.ageInTicks * 2.6f) * 0.08f * charge;
		} else if (state.attackPhase == LoginarAttackPhase.FIRING && state.attackPhaseTicks < 2 * LoginarAttackPhase.TICKS_BETWEEN_SHOTS) {
			float sinceShot = state.attackPhaseTicks % LoginarAttackPhase.TICKS_BETWEEN_SHOTS;
			lunge = Math.max(0f, 1f - sinceShot / 4f);
			target += 1.0f * lunge;
		}

		raiseFrontTentacle(this.tentacleRightFront, TENTACLE_RIGHT_FRONT_POSE, target, 0.3f, raise);
		raiseFrontTentacle(this.tentacleLeftFront, TENTACLE_LEFT_FRONT_POSE, target, 0.3f, raise);
		// Rear back while threatening, and jab forward with each shot
		this.body.xRot += -0.12f * raise + 0.15f * lunge;
		this.antennaLeft.yRot -= 0.2f * raise;
		this.antennaRight.yRot += 0.2f * raise;
	}

	/**
	 * Blends a front tentacle toward a raised angle, tilted outward (positive spread) or inward (negative).
	 */
	private static void raiseFrontTentacle(ModelPart tentacle, PartPose pose, float xRot, float spread, float amount) {
		tentacle.xRot = Mth.lerp(amount, tentacle.xRot, xRot);
		// Positive zRot swings the tip toward -x, so outward is the opposite sign of the root's x
		tentacle.zRot -= Math.signum(pose.x) * spread * amount;
	}

	/**
	 * Rises up with the front tentacles held out, pawing at the air, and tips back to look up at the player.
	 */
	private void setupBegAnim(AnimState state) {
		float beg = smoothstep(state.begAmount);
		float paw = Mth.sin(state.ageInTicks * 0.35f) * 0.15f;
		raiseFrontTentacle(this.tentacleRightFront, TENTACLE_RIGHT_FRONT_POSE, BEG_TENTACLE_ANGLE + paw, 0.1f, beg);
		raiseFrontTentacle(this.tentacleLeftFront, TENTACLE_LEFT_FRONT_POSE, BEG_TENTACLE_ANGLE - paw, 0.1f, beg);
		this.body.xRot -= BEG_LOOK_UP * beg;
		// Antennae perk up
		this.antennaLeft.xRot -= 0.2f * beg;
		this.antennaRight.xRot -= 0.2f * beg;
	}

	/**
	 * The front tentacles curl up toward the body and nibble.
	 */
	private void setupEatAnim(AnimState state) {
		float curl = Mth.sin((float) Math.PI * state.eatProgress);
		float nibble = Mth.sin(state.ageInTicks * 1.6f) * 0.15f;
		raiseFrontTentacle(this.tentacleRightFront, TENTACLE_RIGHT_FRONT_POSE, EAT_TENTACLE_ANGLE + nibble, -0.35f, curl);
		raiseFrontTentacle(this.tentacleLeftFront, TENTACLE_LEFT_FRONT_POSE, EAT_TENTACLE_ANGLE - nibble, -0.35f, curl);
	}

	/**
	 * A happy hop with wiggling antennae when tamed, or an annoyed shake when taming fails.
	 */
	private void setupTameReactionAnim(AnimState state) {
		float progress = state.tameReactionProgress;
		if (state.tameReactionSuccess) {
			float hop = Mth.sin((float) Math.PI * progress);
			moveBodyDown(-3f * hop);
			leanTentacles(0.25f * hop);
			float wiggle = Mth.sin(state.ageInTicks * 2.2f) * 0.4f * hop;
			this.antennaLeft.yRot += wiggle;
			this.antennaRight.yRot += wiggle;
		} else {
			// Shake it off, with antennae flicked back in annoyance
			float fade = 1f - progress;
			this.body.yRot += Mth.sin((float) Math.PI * 5f * progress) * 0.45f * fade;
			this.antennaLeft.xRot -= 0.5f * fade;
			this.antennaRight.xRot -= 0.5f * fade;
		}
	}

	/**
	 * Small standing tells that hint at how the loginar will sit once tamed. Faded out as it sits down.
	 */
	private void setupPersonalityHints(AnimState state, float standing) {
		switch (state.personality) {
			case TUCKED -> leanTentacles(-TENTACLE_HINT_LEAN * standing);
			case SPRAWLER -> leanTentacles(TENTACLE_HINT_LEAN * standing);
			case DROWSY -> {
				// Slower, lazier antenna sway, slightly drooped
				float pi = (float) Math.PI;
				float sway = Mth.cos(state.ageInTicks / 8) * 0.12f;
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

	private void setupSitAnim(AnimState state, float sit) {
		boolean sprawled = state.personality == LoginarPersonality.SPRAWLER;
		// Tucked tentacles fold flatter, so the body can sit lower
		float drop = sprawled ? SPRAWLED_BODY_DROP : TUCKED_BODY_DROP;
		float tentacleAngle = sprawled ? SPRAWLED_TENTACLE_ANGLE : TUCKED_TENTACLE_ANGLE;

		moveBodyDown(drop * sit);
		this.body.xRot *= 1f - sit;

		poseSittingTentacle(this.tentacleRightFront, TENTACLE_RIGHT_FRONT_POSE, sprawled, tentacleAngle, sit, state.ageInTicks, 0f);
		poseSittingTentacle(this.tentacleRightMiddle, TENTACLE_RIGHT_MIDDLE_POSE, sprawled, tentacleAngle, sit, state.ageInTicks, 1f);
		poseSittingTentacle(this.tentacleRightRear, TENTACLE_RIGHT_REAR_POSE, sprawled, tentacleAngle, sit, state.ageInTicks, 2f);
		poseSittingTentacle(this.tentacleLeftFront, TENTACLE_LEFT_FRONT_POSE, sprawled, tentacleAngle, sit, state.ageInTicks, 3f);
		poseSittingTentacle(this.tentacleLeftMiddle, TENTACLE_LEFT_MIDDLE_POSE, sprawled, tentacleAngle, sit, state.ageInTicks, 4f);
		poseSittingTentacle(this.tentacleLeftRear, TENTACLE_LEFT_REAR_POSE, sprawled, tentacleAngle, sit, state.ageInTicks, 5f);

		if (state.personality == LoginarPersonality.DROWSY) {
			setupDrowsyAnim(state, sit);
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
	private void setupDrowsyAnim(AnimState state, float sit) {
		float pi = (float) Math.PI;
		float nodTime = state.ageInTicks % DROWSY_NOD_PERIOD - (DROWSY_NOD_PERIOD - DROWSY_NOD_LENGTH);
		float nod = nodTime > 0f ? Mth.square(Mth.sin(pi * nodTime / DROWSY_NOD_LENGTH)) : 0f;

		this.body.xRot += 0.12f * nod * sit;
		float droop = (0.45f + 0.3f * nod) * sit;
		this.antennaLeft.xRot += droop;
		this.antennaRight.xRot += droop;
		float sway = Mth.cos(state.ageInTicks / 12) * 0.06f;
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

	/**
	 * What the animations need from the entity, gathered once per frame. Mirrors the render state on newer versions.
	 */
	private static final class AnimState {
		float walkAnimationPos;
		float walkAnimationSpeed;
		float ageInTicks;
		LoginarAntennaState antennaState = LoginarAntennaState.NORMAL;
		float threatRaise;
		LoginarAttackPhase attackPhase = LoginarAttackPhase.NONE;
		float attackPhaseTicks;
		float fleeAmount;
		float rainFlinch;
		float begAmount;
		float eatProgress = -1f;
		float tameReactionProgress = -1f;
		boolean tameReactionSuccess;
		boolean walkingOnWater;
		float sitAmount;
		/** Null for wild loginars, which have no personality. */
		@Nullable LoginarPersonality personality;

		void extract(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float partialTicks) {
			Loginar loginar = (Loginar) entity;
			this.walkAnimationPos = limbSwing;
			this.walkAnimationSpeed = limbSwingAmount;
			this.ageInTicks = ageInTicks;
			this.antennaState = loginar.getAntennaState();
			LoginarAnimationTracker tracker = loginar.getAnimationTracker();
			this.threatRaise = tracker.getThreatRaise(partialTicks);
			this.attackPhase = tracker.getAttackPhase();
			this.attackPhaseTicks = tracker.getAttackPhaseTicks(partialTicks);
			this.rainFlinch = tracker.getRainFlinch(partialTicks);
			this.begAmount = tracker.getBegAmount(partialTicks);
			this.fleeAmount = tracker.getFleeAmount(partialTicks);
			this.eatProgress = tracker.getEatProgress(partialTicks);
			this.tameReactionProgress = tracker.getTameReactionProgress(partialTicks);
			this.tameReactionSuccess = tracker.wasTameSuccess();
			this.sitAmount = tracker.getSitAmount(partialTicks);
			if (entity instanceof FriendlyLoginar friendly) {
				this.walkingOnWater = friendly.isWalkingOnWater();
				this.personality = friendly.getPersonality();
			} else {
				this.walkingOnWater = false;
				this.personality = null;
			}
		}
	}
}
