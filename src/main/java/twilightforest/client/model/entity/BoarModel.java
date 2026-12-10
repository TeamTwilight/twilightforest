package twilightforest.client.model.entity;

import net.minecraft.client.model.animal.pig.PigModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

import java.util.Map;

public class BoarModel extends PigModel {
	public static final MeshTransformer BABY_TRANSFORMER = meshDefinition -> {
		MeshDefinition babyMesh = new MeshDefinition();
		for (Map.Entry<String, PartDefinition> entry : meshDefinition.getRoot().getChildren()) {
			String name = entry.getKey();
			PartDefinition part = entry.getValue();
			babyMesh.getRoot().addOrReplaceChild(
				name,
				part.transformed(
					name.equals("head")
						? p -> p.translated(0.0F, 4.0F, 4.0F)
						: p -> p.translated(0.0F, 24.0F, 0.0F).scaled(0.5F)
				)
			);
		}
		return babyMesh;
	};

	public BoarModel(ModelPart root) {
		super(root);
	}

	public static LayerDefinition create() {
		MeshDefinition meshdefinition = PigModel.createBodyMesh(0, true, false, CubeDeformation.NONE);
		PartDefinition partdefinition = meshdefinition.getRoot();

		partdefinition.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 0)
				.addBox(-4.0F, -2.0F, -6.0F, 8.0F, 7.0F, 6.0F)
				.texOffs(28, 0)
				.addBox(-3.0F, 1.0F, -9.0F, 6.0F, 4.0F, 3.0F)
				.texOffs(17, 17)
				.addBox(3.0F, 2.0F, -9.0F, 1.0F, 2.0F, 1.0F)
				.texOffs(17, 17)
				.addBox(-4.0F, 2.0F, -9.0F, 1.0F, 2.0F, 1.0F),
			PartPose.offset(0.0F, 12.0F, -6.0F));

		partdefinition.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(28, 10)
				.addBox(-5.0F, -8.0F, -7.0F, 10.0F, 14.0F, 8.0F),
			PartPose.offsetAndRotation(0.0F, 11.0F, 2.0F, 1.5707963267948966F, 0.0F, 0.0F));

		partdefinition.addOrReplaceChild("right_front_leg", CubeListBuilder.create()
				.texOffs(0, 16)
				.addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
			PartPose.offset(-3.0F, 18.0F, 7.0F));

		partdefinition.addOrReplaceChild("left_front_leg", CubeListBuilder.create()
				.texOffs(0, 16)
				.addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
			PartPose.offset(3.0F, 18.0F, 7.0F));

		partdefinition.addOrReplaceChild("right_hind_leg", CubeListBuilder.create()
				.texOffs(0, 16)
				.addBox(-2.0F, 0.0F, -1.0F, 4.0F, 6.0F, 4.0F),
			PartPose.offset(-3.0F, 18.0F, -5.0F));

		partdefinition.addOrReplaceChild("left_hind_leg", CubeListBuilder.create()
				.texOffs(0, 16)
				.addBox(-2.0F, 0.0F, -1.0F, 4.0F, 6.0F, 4.0F),
			PartPose.offset(3.0F, 18.0F, -5.0F));

		return LayerDefinition.create(meshdefinition, 64, 32);
	}
}
