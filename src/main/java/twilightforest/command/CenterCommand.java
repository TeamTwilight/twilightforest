package twilightforest.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import twilightforest.util.landmarks.LegacyLandmarkPlacements;

@tamaized.beanification.Component
public class CenterCommand {

	public LiteralArgumentBuilder<CommandSourceStack> register() {
		return Commands.literal("center").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).executes(this::run);
	}

	private int run(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack source = ctx.getSource();

		int dx = Mth.floor(source.getPosition().x());
		int dz = Mth.floor(source.getPosition().z());
		BlockPos cc = LegacyLandmarkPlacements.getNearestCenterXZ(dx >> 4, dz >> 4);
		Identifier closestFeature = LegacyLandmarkPlacements.pickLandmarkAtBlock(cc.getX(), cc.getZ(), source.getLevel()).identifier();
		boolean fc = LegacyLandmarkPlacements.blockIsInLandmarkCenter(dx, dz);

		String structurename = Component.translatable(closestFeature.toLanguageKey("structure")).withStyle(ChatFormatting.DARK_GREEN).getString();
		source.sendSuccess(() -> Component.translatable("commands.tffeature.nearest", structurename), false);
		source.sendSuccess(() -> Component.translatable("commands.tffeature.center", cc.toShortString()), false);
		source.sendSuccess(() -> Component.translatable("commands.tffeature.chunk", fc), false);

		return Command.SINGLE_SUCCESS;
	}
}
