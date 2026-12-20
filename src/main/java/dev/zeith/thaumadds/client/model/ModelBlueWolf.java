package dev.zeith.thaumadds.client.model;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.model.ColorableAgeableListModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Wolf;

public class ModelBlueWolf<T extends Wolf>
		extends ColorableAgeableListModel<T>
{
	private final ModelPart head;
	private final ModelPart realHead;
	private final ModelPart body;
	private final ModelPart rightHindLeg;
	private final ModelPart leftHindLeg;
	private final ModelPart rightFrontLeg;
	private final ModelPart leftFrontLeg;
	private final ModelPart tail;
	private final ModelPart realTail;
	private final ModelPart upperBody;
	
	public ModelBlueWolf(ModelPart pRoot)
	{
		this.head = pRoot.getChild("head");
		this.realHead = this.head.getChild("real_head");
		this.body = pRoot.getChild("body");
		this.upperBody = pRoot.getChild("upper_body");
		this.rightHindLeg = pRoot.getChild("right_hind_leg");
		this.leftHindLeg = pRoot.getChild("left_hind_leg");
		this.rightFrontLeg = pRoot.getChild("right_front_leg");
		this.leftFrontLeg = pRoot.getChild("left_front_leg");
		this.tail = pRoot.getChild("tail");
		this.realTail = this.tail.getChild("real_tail");
	}
	
	public static <T extends Wolf> ModelBlueWolf<T> create()
	{
		return new ModelBlueWolf<>(LayerDefinition
				.create(createMeshDefinition(CubeDeformation.NONE), 64, 64)
				.bakeRoot()
		);
	}
	
	public static MeshDefinition createMeshDefinition(CubeDeformation pCubeDeformation)
	{
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		float f = 13.5F;
		PartDefinition partdefinition1 = partdefinition.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(-1.0F, 13.5F, -7.0F));
		partdefinition1.addOrReplaceChild(
				"real_head",
				CubeListBuilder.create()
				               .texOffs(0, 0)
				               .addBox(-2.0F, -3.0F, -2.0F, 6.0F, 6.0F, 4.0F, pCubeDeformation)
				               .texOffs(16, 14)
				               .addBox(-2.0F, -5.0F, 0.0F, 2.0F, 2.0F, 1.0F, pCubeDeformation)
				               .texOffs(16, 14)
				               .addBox(2.0F, -5.0F, 0.0F, 2.0F, 2.0F, 1.0F, pCubeDeformation)
				               .texOffs(0, 10)
				               .addBox(-0.5F, -0.001F, -5.0F, 3.0F, 3.0F, 4.0F, pCubeDeformation),
				PartPose.ZERO
		);
		partdefinition.addOrReplaceChild(
				"body",
				CubeListBuilder.create().texOffs(18, 14).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 9.0F, 6.0F, pCubeDeformation),
				PartPose.offsetAndRotation(0.0F, 14.0F, 2.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
		);
		partdefinition.addOrReplaceChild(
				"upper_body",
				CubeListBuilder.create().texOffs(21, 0).addBox(-3.0F, -3.0F, -3.0F, 8.0F, 6.0F, 7.0F, pCubeDeformation),
				PartPose.offsetAndRotation(-1.0F, 14.0F, -3.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
		);
		
		partdefinition.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(0, 51).addBox(0.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, pCubeDeformation), PartPose.offset(-2.5F, 16.0F, 7.0F));
		partdefinition.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(0, 40).addBox(0.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, pCubeDeformation), PartPose.offset(0.5F, 16.0F, 7.0F));
		partdefinition.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(0, 29)
		                                                                   .addBox(0.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, pCubeDeformation), PartPose.offset(-2.5F, 16.0F, -4.0F)
		);
		partdefinition.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(0, 18).addBox(0.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, pCubeDeformation), PartPose.offset(0.5F, 16.0F, -4.0F));
		
		PartDefinition partdefinition2 = partdefinition.addOrReplaceChild(
				"tail", CubeListBuilder.create(), PartPose.offsetAndRotation(-1.0F, 12.0F, 8.0F, (float) (Math.PI / 5), 0.0F, 0.0F)
		);
		partdefinition2.addOrReplaceChild(
				"real_tail", CubeListBuilder.create().texOffs(9, 18).addBox(0.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, pCubeDeformation), PartPose.ZERO
		);
		return meshdefinition;
	}
	
	@Override
	protected Iterable<ModelPart> headParts()
	{
		return ImmutableList.of(this.head);
	}
	
	@Override
	protected Iterable<ModelPart> bodyParts()
	{
		return ImmutableList.of(this.body, this.rightHindLeg, this.leftHindLeg, this.rightFrontLeg, this.leftFrontLeg, this.tail, this.upperBody);
	}
	
	@Override
	public void prepareMobModel(T pEntity, float pLimbSwing, float pLimbSwingAmount, float pPartialTick)
	{
		if(pEntity.isAngry())
		{
			this.tail.yRot = 0.0F;
		} else
		{
			this.tail.yRot = Mth.cos(pLimbSwing * 0.6662F) * 1.4F * pLimbSwingAmount;
		}
		
		if(pEntity.isInSittingPose())
		{
			this.upperBody.setPos(-1.0F, 16.0F, -3.0F);
			this.upperBody.xRot = (float) (Math.PI * 2.0 / 5.0);
			this.upperBody.yRot = 0.0F;
			this.body.setPos(0.0F, 18.0F, 0.0F);
			this.body.xRot = (float) (Math.PI / 4);
			this.tail.setPos(-1.0F, 21.0F, 6.0F);
			this.rightHindLeg.setPos(-2.5F, 22.7F, 2.0F);
			this.rightHindLeg.xRot = (float) (Math.PI * 3.0 / 2.0);
			this.leftHindLeg.setPos(0.5F, 22.7F, 2.0F);
			this.leftHindLeg.xRot = (float) (Math.PI * 3.0 / 2.0);
			this.rightFrontLeg.xRot = 5.811947F;
			this.rightFrontLeg.setPos(-2.49F, 17.0F, -4.0F);
			this.leftFrontLeg.xRot = 5.811947F;
			this.leftFrontLeg.setPos(0.51F, 17.0F, -4.0F);
		} else
		{
			this.body.setPos(0.0F, 14.0F, 2.0F);
			this.body.xRot = (float) (Math.PI / 2);
			this.upperBody.setPos(-1.0F, 14.0F, -3.0F);
			this.upperBody.xRot = this.body.xRot;
			this.tail.setPos(-1.0F, 12.0F, 8.0F);
			this.rightHindLeg.setPos(-2.5F, 16.0F, 7.0F);
			this.leftHindLeg.setPos(0.5F, 16.0F, 7.0F);
			this.rightFrontLeg.setPos(-2.5F, 16.0F, -4.0F);
			this.leftFrontLeg.setPos(0.5F, 16.0F, -4.0F);
			this.rightHindLeg.xRot = Mth.cos(pLimbSwing * 0.6662F) * 1.4F * pLimbSwingAmount;
			this.leftHindLeg.xRot = Mth.cos(pLimbSwing * 0.6662F + (float) Math.PI) * 1.4F * pLimbSwingAmount;
			this.rightFrontLeg.xRot = Mth.cos(pLimbSwing * 0.6662F + (float) Math.PI) * 1.4F * pLimbSwingAmount;
			this.leftFrontLeg.xRot = Mth.cos(pLimbSwing * 0.6662F) * 1.4F * pLimbSwingAmount;
		}
		
		this.realHead.zRot = pEntity.getHeadRollAngle(pPartialTick) + pEntity.getBodyRollAngle(pPartialTick, 0.0F);
		this.upperBody.zRot = pEntity.getBodyRollAngle(pPartialTick, -0.08F);
		this.body.zRot = pEntity.getBodyRollAngle(pPartialTick, -0.16F);
		this.realTail.zRot = pEntity.getBodyRollAngle(pPartialTick, -0.2F);
	}
	
	@Override
	public void setupAnim(T pEntity, float pLimbSwing, float pLimbSwingAmount, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch)
	{
		this.head.xRot = pHeadPitch * (float) (Math.PI / 180.0);
		this.head.yRot = pNetHeadYaw * (float) (Math.PI / 180.0);
		this.tail.xRot = pAgeInTicks;
	}
}