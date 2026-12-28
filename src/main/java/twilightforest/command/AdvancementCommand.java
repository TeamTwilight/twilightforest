package twilightforest.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;
import twilightforest.network.ShowDebugAdvancementToastPacket;

@tamaized.beanification.Component
public class AdvancementCommand {
	private final SimpleCommandExceptionType ERROR_NOT_RUN_BY_PLAYER = new SimpleCommandExceptionType(Component.translatable("commands.tffeature.not_player"));
	private static final Component DEFAULT_TITLE = Component.translatable("commands.tffeature.advancement.title");
	private static final Component DEFAULT_DESCRIPTION = Component.translatable("commands.tffeature.advancement.description");
	private static final ItemStackTemplate DEFAULT_ICON = new ItemStackTemplate(Items.BARRIER);

	public LiteralArgumentBuilder<CommandSourceStack> register() {
		return Commands.literal("advancement")
			.executes(ctx -> execute(ctx, DEFAULT_TITLE, DEFAULT_DESCRIPTION, DEFAULT_ICON, AdvancementType.TASK))
			.then(Commands.argument("title", StringArgument.string())
				.executes(ctx -> execute(ctx, TFCommand.parseTextArg(ctx, "title", DEFAULT_TITLE), DEFAULT_DESCRIPTION, DEFAULT_ICON, AdvancementType.TASK))
				.then(Commands.argument("description", StringArgument.string())
					.executes(ctx -> execute(ctx, TFCommand.parseTextArg(ctx, "title", DEFAULT_TITLE), TFCommand.parseTextArg(ctx, "description", DEFAULT_DESCRIPTION), DEFAULT_ICON, AdvancementType.TASK))
					.then(Commands.argument("icon", ItemArgument.item())
						.executes(ctx -> execute(ctx, TFCommand.parseTextArg(ctx, "title", DEFAULT_TITLE), TFCommand.parseTextArg(ctx, "description", DEFAULT_DESCRIPTION), TFCommand.parseIconArg(ctx, "icon", DEFAULT_ICON), AdvancementType.TASK))
						.then(Commands.literal("task")
							.executes(ctx -> execute(ctx, TFCommand.parseTextArg(ctx, "title", DEFAULT_TITLE), TFCommand.parseTextArg(ctx, "description", DEFAULT_DESCRIPTION), TFCommand.parseIconArg(ctx, "icon", DEFAULT_ICON), AdvancementType.TASK)))
						.then(Commands.literal("goal")
							.executes(ctx -> execute(ctx, TFCommand.parseTextArg(ctx, "title", DEFAULT_TITLE), TFCommand.parseTextArg(ctx, "description", DEFAULT_DESCRIPTION), TFCommand.parseIconArg(ctx, "icon", DEFAULT_ICON), AdvancementType.GOAL)))
						.then(Commands.literal("challenge")
							.executes(ctx -> execute(ctx, TFCommand.parseTextArg(ctx, "title", DEFAULT_TITLE), TFCommand.parseTextArg(ctx, "description", DEFAULT_DESCRIPTION), TFCommand.parseIconArg(ctx, "icon", DEFAULT_ICON), AdvancementType.CHALLENGE)))
					)
				)
			);
	}

	private int execute(CommandContext<CommandSourceStack> ctx, Component title, Component description, ItemStackTemplate icon, AdvancementType type) throws CommandSyntaxException {
		CommandSourceStack source = ctx.getSource();
		if (!(source.getEntity() instanceof ServerPlayer serverPlayer)) {
			source.sendFailure(Component.translatable("commands.tffeature.not_player"));
			throw ERROR_NOT_RUN_BY_PLAYER.create();
		}

		PacketDistributor.sendToPlayer(serverPlayer, new ShowDebugAdvancementToastPacket(title, description, icon, type));
		source.sendSuccess(() -> Component.translatable("commands.tffeature.advancement.success", title), false);
		return Command.SINGLE_SUCCESS;
	}
}