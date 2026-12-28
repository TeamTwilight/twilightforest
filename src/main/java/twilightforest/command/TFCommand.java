package twilightforest.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStackTemplate;
import tamaized.beanification.Autowired;

@tamaized.beanification.Component
public class TFCommand {

	@Autowired
	private CenterCommand centerCommand;

	@Autowired
	private ConquerCommand conquerCommand;

	@Autowired
	private GenerateBookCommand generateBookCommand;

	@Autowired
	private InfoCommand infoCommand;

	@Autowired
	private MapBiomesCommand mapBiomesCommand;

	@Autowired
	private MapLocatorCommand mapLocatorCommand;

	@Autowired
	private ShieldCommand shieldCommand;

	@Autowired
	private SinisterSpawnerCommand spawnerCommand;

	@Autowired
	private DisplayPiecesCommand displayPiecesCommand;

	@Autowired
	private CountLootCommand countLootCommand;

	@Autowired
	private CountTemplateCommand countTemplateCommand;

	@Autowired
	private StructureDistanceCommand structureDistanceCommand;

	@Autowired
	private ClearDisplayCommand clearDisplayCommand;

	@Autowired
	private TravellersGearCommand travellersGearCommand;

	@Autowired
	private TFTeleportCommand tfTeleportCommand;

	@Autowired
	private AdvancementCommand advancementCommand;

	public static Component parseTextArg(CommandContext<CommandSourceStack> ctx, String name, Component fallback) {
		try {
			String value = StringArgumentType.getString(ctx, name);
			return value.isBlank() ? fallback : Component.literal(value);
		} catch (IllegalArgumentException ignored) {
			return fallback;
		}
	}

	public static ItemStackTemplate parseIconArg(CommandContext<CommandSourceStack> ctx, String name, ItemStackTemplate fallback) {
		try {
			ItemInput input = ItemArgument.getItem(ctx, name);
			return new ItemStackTemplate(input.item(), input.components());
		} catch (IllegalArgumentException ignored) {
			return fallback;
		}
	}

	public void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> structureBranch = Commands.literal("structure_util")
			.then(displayPiecesCommand.register())
			.then(clearDisplayCommand.register())
			.then(countLootCommand.register())
			.then(countTemplateCommand.register())
			.then(structureDistanceCommand.register());

		LiteralArgumentBuilder<CommandSourceStack> builder = Commands.literal("twilightforest")
			.executes(this::run)
			.then(advancementCommand.register())
			.then(tfTeleportCommand.register())
			.then(centerCommand.register())
			.then(mapLocatorCommand.register())
			.then(conquerCommand.register())
			.then(generateBookCommand.register())
			.then(infoCommand.register())
			.then(mapBiomesCommand.register())
			.then(shieldCommand.register())
			.then(spawnerCommand.register())
			.then(travellersGearCommand.register())
			.then(structureBranch);
		LiteralCommandNode<CommandSourceStack> node = dispatcher.register(builder);
		dispatcher.register(Commands.literal("tf").executes(this::run).redirect(node));
		dispatcher.register(Commands.literal("tffeature").executes(this::run).redirect(node));
	}

	private int run(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		throw new SimpleCommandExceptionType(Component.translatable("commands.tffeature.usage", ctx.getInput())).create();
	}
}
