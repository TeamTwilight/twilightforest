package twilightforest.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.advancements.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@tamaized.beanification.Component
public class AdvancementCommand {
	private static final Identifier MOCK_ADVANCEMENT_ID = Identifier.fromNamespaceAndPath("twilightforest", "mock_advancement");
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

	private int execute(CommandContext<CommandSourceStack> ctx, Component title, Component description, ItemStackTemplate icon, AdvancementType type) {
		if (FMLEnvironment.getDist() == Dist.CLIENT)
			ClientToastHelper.showToast(ctx, title, description, icon, type);
		return Command.SINGLE_SUCCESS;
	}

	@OnlyIn(Dist.CLIENT)
	private static final class ClientToastHelper {
		private static void showToast(CommandContext<CommandSourceStack> ctx, Component title, Component description, ItemStackTemplate icon, AdvancementType type) {
			Minecraft minecraft = Minecraft.getInstance();
			if (minecraft.level == null) {
				ctx.getSource().sendFailure(Component.literal("Client level is not available."));
				return;  // should never happen
			}
			DisplayInfo display = new DisplayInfo(icon, title, description, Optional.empty(), type, true, false, false);
			Advancement mockAdvancement = new Advancement(Optional.empty(), Optional.of(display), AdvancementRewards.EMPTY, Map.of(), new AdvancementRequirements(List.of()), false);
			AdvancementHolder holder = new AdvancementHolder(MOCK_ADVANCEMENT_ID, mockAdvancement);
			minecraft.gui.toastManager().addToast(new AdvancementToast(holder));
			ctx.getSource().sendSuccess(() -> Component.literal("Displayed mock advancement toast: ").append(title), false);
		}
	}
}