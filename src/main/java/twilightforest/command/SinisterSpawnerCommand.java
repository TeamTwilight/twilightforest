package twilightforest.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.*;
import net.minecraft.commands.arguments.LootTableArgument;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import twilightforest.block.entity.spawner.SinisterSpawnerBlockEntity;

import java.util.stream.Stream;

@tamaized.beanification.Component
public class SinisterSpawnerCommand {
	public static final SuggestionProvider<CommandSourceStack> SUGGEST_LOOT_TABLE = SuggestionProviders.serverOnly((server, _, builder) -> {
		Stream<Identifier> lootTables = server.registryAccess().lookupOrThrow(Registries.LOOT_TABLE).listElements().map(holder -> holder.key().identifier());
		return SuggestionContext.suggestResource(lootTables, builder);
	});

	public LiteralArgumentBuilder<CommandSourceStack> register() {
		return Commands.literal("sinister_spawner")
			.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
			.then(Commands.literal("add_particle").then(Commands.argument("particle", ParticleArgument.particle()).then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(this::addParticle))))
			.then(Commands.literal("remove_particle").then(Commands.argument("particle", ParticleArgument.particle()).then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(this::removeParticle))))
			.then(Commands.literal("set_loot").then(Commands.argument("loot", LootTableArgument.lootTable(LootContextParamSets.ALL_PARAMS)).suggests(SUGGEST_LOOT_TABLE).then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(this::setLootTable))))
			.then(Commands.literal("clear_loot").then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(this::clearLootTable)))
			;
	}

	private int addParticle(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		ParticleOptions options = ParticleArgument.getParticle(context, "particle");
		BlockPos pos = BlockPosArgument.getLoadedBlockPos(context, "pos");

		if (context.getSource().getLevel().getBlockEntity(pos) instanceof SinisterSpawnerBlockEntity entity) {
			if (entity.addParticle(options, true))
				return 1;
		}

		return 0;
	}

	private int removeParticle(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		ParticleOptions options = ParticleArgument.getParticle(context, "particle");
		BlockPos pos = BlockPosArgument.getLoadedBlockPos(context, "pos");

		if (context.getSource().getLevel().getBlockEntity(pos) instanceof SinisterSpawnerBlockEntity entity) {
			if (entity.removeParticle(options, true))
				return 1;
		}

		return 0;
	}

	private int setLootTable(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		BlockPos pos = BlockPosArgument.getLoadedBlockPos(context, "pos");
		Holder<LootTable> loot = LootTableArgument.getLootTable(context, "loot").validateAndGet(LootContextParamSets.ALL_PARAMS);

		if (context.getSource().getLevel().getBlockEntity(pos) instanceof SinisterSpawnerBlockEntity entity)
			if (entity.setLootTable(loot.keyOrNull()))
				return 1;

		return 0;
	}

	private int clearLootTable(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		BlockPos pos = BlockPosArgument.getLoadedBlockPos(context, "pos");

		if (context.getSource().getLevel().getBlockEntity(pos) instanceof SinisterSpawnerBlockEntity entity)
			if (entity.setLootTable(null))
				return 1;

		return 0;
	}
}
