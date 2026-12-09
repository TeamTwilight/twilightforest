package twilightforest.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.fml.loading.FMLEnvironment;
import twilightforest.events.EntityEvents;
import twilightforest.util.landmarks.LandmarkUtil;
import twilightforest.world.components.structures.start.TFStructureStart;
import twilightforest.world.components.structures.util.LandmarkStructure;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.StringJoiner;

@tamaized.beanification.Component
public class InfoCommand {

	public LiteralArgumentBuilder<CommandSourceStack> register() {
		return Commands.literal("info").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).executes(this::run);
	}

	private int run(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack source = ctx.getSource();
		ServerLevel level = source.getLevel();

		BlockPos pos = BlockPos.containing(source.getPosition());

		Optional<Registry<Structure>> possibleStructureRegistry = level.registryAccess().lookup(Registries.STRUCTURE);
		Optional<StructureStart> possibleNearLandmark = LandmarkUtil.locateNearestLandmarkStart(level, SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));

		if (possibleNearLandmark.isEmpty() || !(possibleNearLandmark.get().getStructure() instanceof LandmarkStructure landmarkStructure))
			return 0;
		StructureStart structureStart = possibleNearLandmark.get();

		Identifier key = possibleStructureRegistry.orElseThrow().getKey(landmarkStructure);

		if (FMLEnvironment.isProduction()) {
			source.sendSuccess(() -> Component.translatable("commands.tffeature.info.wip").withStyle(ChatFormatting.RED, ChatFormatting.BOLD), false);
		}

		// nearest feature
		String structureName = Component.translatable("structure." + key.getNamespace() + "." + key.getPath()).getString();
		source.sendSuccess(() -> Component.translatable("commands.tffeature.nearest", structureName), false);

		BoundingBox boundingBox = structureStart.getBoundingBox();

		StringJoiner boxInfo = new StringJoiner(", ", "[", "]");
		boxInfo.add("" + boundingBox.minX());
		boxInfo.add("" + boundingBox.minY());
		boxInfo.add("" + boundingBox.minZ());
		boxInfo.add("" + boundingBox.maxX());
		boxInfo.add("" + boundingBox.maxY());
		boxInfo.add("" + boundingBox.maxZ());
		source.sendSuccess(() -> Component.translatable("commands.tffeature.structure.boundaries", boxInfo.toString()), false);

		if (boundingBox.isInside(pos)) {
			source.sendSuccess(() -> Component.translatable("commands.tffeature.structure.inside").withStyle(ChatFormatting.BOLD, ChatFormatting.GREEN), false);

			if (structureStart instanceof TFStructureStart tfStructureStart) {
				source.sendSuccess(() -> Component.translatable("commands.tffeature.structure.conquer.status", tfStructureStart.isConquered()).withStyle(ChatFormatting.BOLD, tfStructureStart.isConquered() ? ChatFormatting.GREEN : ChatFormatting.RED), false);
			}

			// what is the spawn list
			List<Weighted<MobSpawnSettings.SpawnerData>> spawnList = new ArrayList<>();

			EntityEvents.gatherPotentialSpawns(level.structureManager(), MobCategory.MONSTER, pos, spawnList::add);

			if (!spawnList.isEmpty()) {
				source.sendSuccess(() -> Component.translatable("commands.tffeature.structure.spawn_list").withStyle(ChatFormatting.UNDERLINE), false);
				spawnList.forEach(entry -> source.sendSuccess(() -> Component.translatable("commands.tffeature.structure.spawn_info", entry.value().type().getDescription().getString(), entry.weight()), false));
			}
		} else {
			source.sendSuccess(() -> Component.translatable("commands.tffeature.structure.outside").withStyle(ChatFormatting.BOLD, ChatFormatting.RED), false);
		}

		return Command.SINGLE_SUCCESS;
	}

}
