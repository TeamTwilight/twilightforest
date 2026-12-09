package twilightforest.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.common.util.FakePlayer;
import org.jspecify.annotations.Nullable;
import twilightforest.world.components.structures.util.StructureHints;

@tamaized.beanification.Component
public class GenerateBookCommand {

	private final SimpleCommandExceptionType ERROR_NOT_RUN_BY_PLAYER = new SimpleCommandExceptionType(Component.translatable("commands.tffeature.not_player"));

	public LiteralArgumentBuilder<CommandSourceStack> register() {
		return Commands.literal("genbook")
			.executes(context -> generateBook(context.getSource(), null))
			.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS))
			.then(Commands.argument("structure", ResourceArgument.resource(Registries.STRUCTURE))
				.executes(context -> generateBook(context.getSource(), ResourceArgument.getStructure(context, "structure"))));
	}

	private int generateBook(CommandSourceStack source, Holder.@Nullable Reference<Structure> structureKey) throws CommandSyntaxException {
		if (!(source.getEntity() instanceof Player player) || player instanceof FakePlayer)
			throw ERROR_NOT_RUN_BY_PLAYER.create();
		if (structureKey == null) {
			for (Structure structure : source.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE).stream().toList()) {
				if (structure instanceof StructureHints hint) {
					ItemStackTemplate book = hint.createHintBook(source.getLevel().registryAccess());
					if (!book.create().isEmpty()) {
						if (!player.addItem(book.create())) {
							player.drop(book.create(), true, Prediction.SERVER_ONLY);
						}
					}
				}
			}
		} else {
			if (structureKey.value() instanceof StructureHints hint) {
				ItemStackTemplate book = hint.createHintBook(source.getLevel().registryAccess());
				if (!book.create().isEmpty()) {
					if (!player.addItem(book.create())) {
						player.drop(book.create(), true, Prediction.SERVER_ONLY);
					}
				}
			} else {
				ItemStackTemplate book = StructureHints.HintConfig.defaultBook();
				if (!player.addItem(book.create())) {
					player.drop(book.create(), true, Prediction.SERVER_ONLY);
				}
			}
		}
		return Command.SINGLE_SUCCESS;
	}
}
