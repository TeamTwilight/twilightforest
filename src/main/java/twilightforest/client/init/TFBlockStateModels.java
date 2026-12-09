package twilightforest.client.init;

import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import twilightforest.TwilightForestMod;
import twilightforest.client.model.block.aurorablock.UnbakedNoiseVaryingBlockStateModel;
import twilightforest.client.model.block.connected.UnbakedConnectedTextureModel;
import twilightforest.client.model.block.forcefield.UnbakedForceFieldBlockStateModel;
import twilightforest.client.model.block.giantblock.UnbakedGiantBlockStateModel;
import twilightforest.client.model.block.patch.UnbakedPlantPatchBlockStateModel;

public final class TFBlockStateModels {

	public static final DeferredRegister<MapCodec<? extends CustomUnbakedBlockStateModel>> BLOCK_STATE_MODEL_TYPES = DeferredRegister.create(NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_TYPE, TwilightForestMod.ID);

	public static final DeferredHolder<MapCodec<? extends CustomUnbakedBlockStateModel>, MapCodec<UnbakedConnectedTextureModel>> CONNECTED_TEXTURE = BLOCK_STATE_MODEL_TYPES.register("connected_texture_block", () -> UnbakedConnectedTextureModel.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends CustomUnbakedBlockStateModel>, MapCodec<UnbakedForceFieldBlockStateModel>> FORCE_FIELD = BLOCK_STATE_MODEL_TYPES.register("force_field", () -> UnbakedForceFieldBlockStateModel.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends CustomUnbakedBlockStateModel>, MapCodec<UnbakedGiantBlockStateModel>> GIANT = BLOCK_STATE_MODEL_TYPES.register("giant_block", () -> UnbakedGiantBlockStateModel.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends CustomUnbakedBlockStateModel>, MapCodec<UnbakedNoiseVaryingBlockStateModel>> NOISE_VARYING = BLOCK_STATE_MODEL_TYPES.register("noise_varying", () -> UnbakedNoiseVaryingBlockStateModel.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends CustomUnbakedBlockStateModel>, MapCodec<UnbakedPlantPatchBlockStateModel>> PLANT_PATCH = BLOCK_STATE_MODEL_TYPES.register("plant_patch", () -> UnbakedPlantPatchBlockStateModel.MAP_CODEC);
}
