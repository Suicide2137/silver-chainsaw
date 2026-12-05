package com.example.modobozu.client.model;

import com.example.modobozu.animals.BossCowEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class CowBossModel extends EntityModel<BossCowEntity> {

	private final ModelPart root;
	private final ModelPart lower_body;
	private final ModelPart upper_body;
	private final ModelPart Larm;
	private final ModelPart Larm_lower;
	private final ModelPart hammer;
	private final ModelPart Rarm;
	private final ModelPart Rarm_lower;
	private final ModelPart head;
	private final ModelPart Rightleg;
	private final ModelPart Rightleg_lower;
	private final ModelPart Leftleg;
	private final ModelPart Leftleg_lower;

	// Base rotations captured at construction so animation adds on top.
	private final float rightLegBaseX, leftLegBaseX;
	private final float rightLegLowerBaseX, leftLegLowerBaseX;
	private final float lowerBodyBaseX, upperBodyBaseX;
	private final float rArmBaseX, lArmBaseX;
	private final float rArmBaseY, rArmBaseZ;
	private final float lArmBaseY, lArmBaseZ;
	private final float rightLegBaseZ, leftLegBaseZ;
	private final float rArmLowerBaseX, lArmLowerBaseX;

	// Base position of the hammer bone. We offset this during the spin.
	private final float hammerBaseX, hammerBaseY, hammerBaseZ;

	public CowBossModel(ModelPart root) {
		this.root = root.getChild("root");
		this.lower_body = this.root.getChild("lower_body");
		this.upper_body = this.lower_body.getChild("upper_body");
		this.Larm = this.upper_body.getChild("Larm");
		this.Larm_lower = this.Larm.getChild("Larm_lower");
		this.hammer = this.Larm_lower.getChild("hammer");
		this.Rarm = this.upper_body.getChild("Rarm");
		this.Rarm_lower = this.Rarm.getChild("Rarm_lower");
		this.head = this.upper_body.getChild("head");
		this.Rightleg = this.lower_body.getChild("Rightleg");
		this.Rightleg_lower = this.Rightleg.getChild("Rightleg_lower");
		this.Leftleg = this.lower_body.getChild("Leftleg");
		this.Leftleg_lower = this.Leftleg.getChild("Leftleg_lower");

		this.rightLegBaseX = this.Rightleg.xRot;
		this.leftLegBaseX = this.Leftleg.xRot;
		this.rightLegLowerBaseX = this.Rightleg_lower.xRot;
		this.leftLegLowerBaseX = this.Leftleg_lower.xRot;
		this.lowerBodyBaseX = this.lower_body.xRot;
		this.upperBodyBaseX = this.upper_body.xRot;
		this.rArmBaseX = this.Rarm.xRot;
		this.lArmBaseX = this.Larm.xRot;
		this.rArmBaseY = this.Rarm.yRot;
		this.rArmBaseZ = this.Rarm.zRot;
		this.lArmBaseY = this.Larm.yRot;
		this.lArmBaseZ = this.Larm.zRot;
		this.rightLegBaseZ = this.Rightleg.zRot;
		this.leftLegBaseZ = this.Leftleg.zRot;
		this.rArmLowerBaseX = this.Rarm_lower.xRot;
		this.lArmLowerBaseX = this.Larm_lower.xRot;

		this.hammerBaseX = this.hammer.x;
		this.hammerBaseY = this.hammer.y;
		this.hammerBaseZ = this.hammer.z;
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root",
				CubeListBuilder.create(),
				PartPose.offset(0.0F, 4.0F, 0.0F));

		PartDefinition lower_body = root.addOrReplaceChild("lower_body",
				CubeListBuilder.create(),
				PartPose.offsetAndRotation(0.2582F, -11.5485F, 2.9562F, -1.5708F, 0.0308F, 0.0738F));

		lower_body.addOrReplaceChild("body_r1",
				CubeListBuilder.create().texOffs(110, 81)
						.addBox(-4.1902F, 0.1021F, -7.0309F, 8.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-0.5254F, -3.0388F, -1.4257F, 1.5708F, 0.0698F, 0.0F));

		lower_body.addOrReplaceChild("body_r2",
				CubeListBuilder.create().texOffs(0, 71)
						.addBox(-10.0F, -23.0F, -6.0F, 19.0F, 12.0F, 10.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.4746F, -3.0388F, 18.5743F, 1.5708F, 0.0698F, 0.0F));

		PartDefinition upper_body = lower_body.addOrReplaceChild("upper_body",
				CubeListBuilder.create(),
				PartPose.offset(-0.9855F, -2.0297F, -12.1767F));

		upper_body.addOrReplaceChild("cube_r1",
				CubeListBuilder.create().texOffs(0, 42)
						.addBox(-10.4393F, -9.0F, -16.4803F, 22.0F, 12.0F, 17.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 3.0F, 8.0F, 0.0F, 0.0698F, -0.0009F));

		PartDefinition Larm = upper_body.addOrReplaceChild("Larm",
				CubeListBuilder.create()
						.texOffs(84, 18).addBox(-2.3841F, -2.7624F, -4.0798F, 10.0F, 8.0F, 10.0F, new CubeDeformation(0.0F))
						.texOffs(78, 42).addBox(-2.3841F, 5.2376F, -4.6798F, 12.0F, 9.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(12.5954F, 0.8916F, -8.4241F, 1.5681F, 0.0738F, -0.031F));

		PartDefinition Larm_lower = Larm.addOrReplaceChild("Larm_lower",
				CubeListBuilder.create()
						.texOffs(58, 71).addBox(-6.0F, -1.5F, -2.3F, 12.0F, 10.0F, 14.0F, new CubeDeformation(0.0F))
						.texOffs(0, 93).addBox(-4.0F, 7.5F, -1.7F, 8.0F, 10.0F, 10.0F, new CubeDeformation(0.0F)),
				PartPose.offset(3.6159F, 15.7376F, -2.3798F));

		PartDefinition hammer = Larm_lower.addOrReplaceChild("hammer",
				CubeListBuilder.create().texOffs(40, 100)
						.addBox(-2.1418F, -1.7948F, -27.3879F, 4.0F, 4.0F, 38.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-0.3367F, 11.4623F, -2.3778F, 0.0F, 0.0F, 0.0F));

		hammer.addOrReplaceChild("cube_r2",
				CubeListBuilder.create().texOffs(117, 105)
						.addBox(-1.0F, -11.0F, -1.0F, 2.0F, 11.0F, 11.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.3918F, 5.2052F, -36.3879F, 0.0F, 0.0F, 1.5708F));

		hammer.addOrReplaceChild("cube_r3",
				CubeListBuilder.create().texOffs(117, 105)
						.addBox(-1.0F, -11.0F, -1.0F, 2.0F, 11.0F, 11.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.3918F, -5.2948F, -36.3879F, 0.0F, 0.0F, 1.5708F));

		hammer.addOrReplaceChild("cube_r4",
				CubeListBuilder.create().texOffs(4, 117)
						.addBox(-9.5F, -4.5F, -4.5F, 20.0F, 9.0F, 9.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.1082F, 0.7052F, -31.8879F, 0.0F, 0.0F, 1.5708F));

		PartDefinition Rarm = upper_body.addOrReplaceChild("Rarm",
				CubeListBuilder.create()
						.texOffs(84, 18).addBox(-6.9579F, -4.2021F, -3.2311F, 10.0F, 8.0F, 10.0F, new CubeDeformation(0.0F))
						.texOffs(78, 42).addBox(-8.9579F, 3.7979F, -4.8311F, 12.0F, 9.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-14.6416F, 1.5889F, -4.967F, 1.5681F, 0.0738F, -0.031F));

		Rarm.addOrReplaceChild("Rarm_lower",
				CubeListBuilder.create()
						.texOffs(58, 71).addBox(-6.5F, -3.5F, -1.8F, 12.0F, 10.0F, 14.0F, new CubeDeformation(0.0F))
						.texOffs(0, 93).addBox(-3.5F, 5.5F, -0.2F, 8.0F, 10.0F, 10.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-2.4579F, 16.2979F, -3.0311F));

		upper_body.addOrReplaceChild("head",
				CubeListBuilder.create()
						.texOffs(92, 95).addBox(-4.0F, -2.875F, -1.875F, 8.0F, 8.0F, 7.0F, new CubeDeformation(0.0F))
						.texOffs(78, 65).addBox(-3.0F, 2.125F, -2.875F, 6.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
						.texOffs(84, 36).addBox(-5.0F, -3.875F, -0.875F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
						.texOffs(84, 36).addBox(4.0F, -3.875F, -0.875F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.2061F, 1.1375F, -13.239F, 1.5672F, 0.0671F, -0.0236F));

		PartDefinition Rightleg = lower_body.addOrReplaceChild("Rightleg",
				CubeListBuilder.create().texOffs(36, 95)
						.addBox(-6.0538F, -1.9603F, -3.4438F, 8.0F, 12.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.5356F, -1.3526F, 9.7968F, 1.5681F, 0.0738F, -0.031F));

		Rightleg.addOrReplaceChild("Rightleg_lower",
				CubeListBuilder.create().texOffs(110, 65)
						.addBox(-2.0F, -6.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-2.0538F, 16.0397F, -0.0438F));

		PartDefinition Leftleg = lower_body.addOrReplaceChild("Leftleg",
				CubeListBuilder.create().texOffs(36, 95)
						.addBox(-2.946F, -3.0317F, -2.4162F, 8.0F, 12.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.4388F, -0.5999F, 10.2073F, 1.5681F, 0.0738F, -0.031F));

		Leftleg.addOrReplaceChild("Leftleg_lower",
				CubeListBuilder.create().texOffs(110, 65).mirror()
						.addBox(-2.0F, -6.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
						.mirror(false),
				PartPose.offset(1.054F, 14.9683F, 0.9838F));

		return LayerDefinition.create(meshdefinition, 256, 256);
	}

	@Override
	public void setupAnim(BossCowEntity entity, float limbSwing, float limbSwingAmount,
						  float ageInTicks, float netHeadYaw, float headPitch) {

		// ----- Reset all bones to base pose every frame -----
		this.Rarm.xRot = this.rArmBaseX;
		this.Rarm.yRot = this.rArmBaseY;
		this.Rarm.zRot = this.rArmBaseZ;
		this.Larm.xRot = this.lArmBaseX;
		this.Larm.yRot = this.lArmBaseY;
		this.Larm.zRot = this.lArmBaseZ;
		this.Rarm_lower.xRot = this.rArmLowerBaseX;
		this.Larm_lower.xRot = this.lArmLowerBaseX;
		this.hammer.xRot = 0f;
		this.hammer.yRot = 0f;
		this.hammer.zRot = 0f;
		this.hammer.x = this.hammerBaseX;
		this.hammer.y = this.hammerBaseY;
		this.hammer.z = this.hammerBaseZ;
		this.hammer.visible = true;   // NEW — reset visibility every frame
		this.Rightleg.xRot = this.rightLegBaseX;
		this.Rightleg.zRot = this.rightLegBaseZ;
		this.Leftleg.xRot = this.leftLegBaseX;
		this.Leftleg.zRot = this.leftLegBaseZ;
		this.Rightleg_lower.xRot = this.rightLegLowerBaseX;
		this.Leftleg_lower.xRot = this.leftLegLowerBaseX;
		this.lower_body.xRot = this.lowerBodyBaseX;
		this.upper_body.xRot = this.upperBodyBaseX;

		// ----- Legs (walk cycle) -----
		float swing = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;

		this.Rightleg.xRot = this.rightLegBaseX + swing;
		this.Leftleg.xRot = this.leftLegBaseX - swing;

		this.Rightleg_lower.xRot = this.rightLegLowerBaseX + Math.max(0f, swing) * 0.6f;
		this.Leftleg_lower.xRot = this.leftLegLowerBaseX + Math.max(0f, -swing) * 0.6f;

		// ----- Torso bob -----
		float swingAbs = Math.abs(swing);
		this.lower_body.xRot = this.lowerBodyBaseX + swingAbs * 0.03f;
		this.upper_body.xRot = this.upperBodyBaseX - swingAbs * 0.02f;

		// ----- Arms (contralateral gait) -----
		float armSwing = Mth.cos(limbSwing * 0.6662F + (float) Math.PI)
				* 1.2F * limbSwingAmount;

		this.Rarm.xRot = this.rArmBaseX + armSwing;
		this.Larm.xRot = this.lArmBaseX - armSwing;

		// Idle breathing when standing still.
		if (limbSwingAmount < 0.01f) {
			float breathe = Mth.cos(ageInTicks * 0.05f) * 0.04f;
			this.Rarm.xRot = this.rArmBaseX + breathe;
			this.Larm.xRot = this.lArmBaseX + breathe;
		}

		// ================================================================
		// ATTACK OVERRIDES — replace idle pose when attacking
		// ================================================================
		int attackType = entity.getAttackType();
		int tick = entity.getAttackTick();

		if (attackType == 1) {
			applySpinAttackPose(tick);
		} else if (attackType == 2) {
			applySlamAttackPose(tick);
		} else if (attackType == 3) {          // NEW
			applyThrowHammerPose(tick);        // NEW
		}
	}

	private void applySpinAttackPose(int tick) {
		final int WINDUP = 20;

		if (tick <= WINDUP) {
			float p = tick / (float) WINDUP;

			this.upper_body.xRot = this.upperBodyBaseX - 0.45f * p;
			this.lower_body.xRot = this.lowerBodyBaseX - 0.15f * p;

			this.Larm.xRot = this.lArmBaseX - 1.7f * p;
			this.Rarm.xRot = this.rArmBaseX - 1.7f * p;

			this.Rarm.yRot = this.rArmBaseY + 0.6f * p;
			this.Rarm.zRot = this.rArmBaseZ + 0.4f * p;

			this.hammer.xRot = -0.4f * p;

			this.Rightleg.zRot = this.rightLegBaseZ + 0.15f * p;
			this.Leftleg.zRot = this.leftLegBaseZ - 0.15f * p;

		} else {
			int spinTick = tick - WINDUP;

			this.upper_body.xRot = this.upperBodyBaseX + 0.35f;
			this.lower_body.xRot = this.lowerBodyBaseX + 0.15f;

			this.Larm.xRot = this.lArmBaseX - 1.3f;
			this.Rarm.xRot = this.rArmBaseX - 1.3f;

			this.Larm.yRot = this.lArmBaseY + 0.9f;
			this.Rarm.yRot = this.rArmBaseY - 0.9f;

			this.Larm_lower.xRot = this.lArmLowerBaseX - 1.0f;
			this.Rarm_lower.xRot = this.rArmLowerBaseX - 1.0f;

			this.hammer.xRot = 1.57f;
			this.hammer.yRot = 1.5f;
			this.hammer.y = this.hammerBaseY + 10f;
			this.hammer.z = this.hammerBaseZ + 5f;

			this.Rightleg.xRot = this.rightLegBaseX + 0.30f;
			this.Leftleg.xRot = this.leftLegBaseX - 0.30f;
			this.Rightleg.zRot = this.rightLegBaseZ + 0.25f;
			this.Leftleg.zRot = this.leftLegBaseZ - 0.25f;
			this.Rightleg_lower.xRot = this.rightLegLowerBaseX - 0.25f;
			this.Leftleg_lower.xRot = this.leftLegLowerBaseX - 0.25f;

			float bob = Mth.cos(spinTick * 0.4f) * 0.04f;
			this.upper_body.xRot += bob;
		}
	}

	private void applySlamAttackPose(int tick) {
		final int RAISE = 25;
		final int SLAM_END = 30;
		final int TOTAL = 60;

		if (tick <= RAISE) {
			float p = tick / (float) RAISE;

			this.upper_body.xRot = this.upperBodyBaseX - 0.5f * p;
			this.lower_body.xRot = this.lowerBodyBaseX - 0.1f * p;

			this.Larm.xRot = this.lArmBaseX - 1.9f * p;
			this.Rarm.xRot = this.rArmBaseX - 1.9f * p;

			this.hammer.xRot = -0.5f * p;

			this.Rightleg.zRot = this.rightLegBaseZ + 0.1f * p;
			this.Leftleg.zRot = this.leftLegBaseZ - 0.1f * p;

		} else if (tick <= SLAM_END) {
			float p = (tick - RAISE) / (float)(SLAM_END - RAISE);

			this.upper_body.xRot = this.upperBodyBaseX + 0.7f * p;
			this.lower_body.xRot = this.lowerBodyBaseX + 0.2f * p;

			this.Larm.xRot = this.lArmBaseX - 1.9f + 3.5f * p;
			this.Rarm.xRot = this.rArmBaseX - 1.9f + 3.5f * p;

			this.hammer.xRot = -0.5f + 2.5f * p;

			this.Rightleg_lower.xRot = this.rightLegLowerBaseX - 0.4f * p;
			this.Leftleg_lower.xRot = this.leftLegLowerBaseX - 0.4f * p;

		} else {
			float p = (tick - SLAM_END) / (float)(TOTAL - SLAM_END);

			this.upper_body.xRot = this.upperBodyBaseX + 0.7f * (1f - p);
			this.lower_body.xRot = this.lowerBodyBaseX + 0.2f * (1f - p);

			this.Larm.xRot = this.lArmBaseX + 1.6f * (1f - p);
			this.Rarm.xRot = this.rArmBaseX + 1.6f * (1f - p);

			this.hammer.xRot = 2.0f * (1f - p);

			this.Rightleg_lower.xRot = this.rightLegLowerBaseX - 0.4f * (1f - p);
			this.Leftleg_lower.xRot = this.leftLegLowerBaseX - 0.4f * (1f - p);
		}
	}

	// NEW — Throw-hammer attack pose (type 3)
	private void applyThrowHammerPose(int tick) {
		final int WINDUP = 20;
		final int RELEASE_END = 25;
		final int TOTAL = 50;
		final int RELEASE_TICK = 21;  // must match ThrowHammerAttack.RELEASE_TICK

		if (tick <= WINDUP) {
			// Windup — arm raises back, torso twists slightly
			float p = tick / (float) WINDUP;

			this.upper_body.xRot = this.upperBodyBaseX - 0.2f * p;
			this.Larm.xRot = this.lArmBaseX - 1.5f * p;
			this.Larm.yRot = this.lArmBaseY - 0.3f * p;
			this.hammer.xRot = -0.3f * p;

		} else if (tick <= RELEASE_END) {
			// Release — arm whips forward
			float p = (tick - WINDUP) / (float)(RELEASE_END - WINDUP);

			this.upper_body.xRot = this.upperBodyBaseX - 0.2f + 0.5f * p;
			this.Larm.xRot = this.lArmBaseX - 1.5f + 2.8f * p;
			this.Larm.yRot = this.lArmBaseY - 0.3f + 0.3f * p;
			this.hammer.xRot = -0.3f + 0.8f * p;

			// Hide the hammer the moment the projectile actually spawns
			if (tick >= RELEASE_TICK) {
				this.hammer.visible = false;
			}

		} else {
			// Recovery — arm returns to idle
			float p = (tick - RELEASE_END) / (float)(TOTAL - RELEASE_END);

			this.upper_body.xRot = this.upperBodyBaseX + 0.3f * (1f - p);
			this.Larm.xRot = this.lArmBaseX + 1.3f * (1f - p);
			this.Larm.yRot = this.lArmBaseY;
			this.hammer.visible = false;
		}
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer,
							   int packedLight, int packedOverlay, int color) {
		this.root.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
	}
}