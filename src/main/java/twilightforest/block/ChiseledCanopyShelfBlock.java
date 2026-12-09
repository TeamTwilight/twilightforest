package twilightforest.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jspecify.annotations.Nullable;
import twilightforest.block.entity.bookshelf.ChiseledCanopyShelfBlockEntity;
import twilightforest.init.TFBlockEntities;
import twilightforest.init.TFSounds;
import twilightforest.network.ParticlePacket;

import java.util.OptionalInt;

public class ChiseledCanopyShelfBlock extends ChiseledBookShelfBlock {
	public static final BooleanProperty SPAWNER = BooleanProperty.create("spawner");

	public ChiseledCanopyShelfBlock(Properties properties) {
		super(properties);
		BlockState blockstate = this.getStateDefinition().any().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH).setValue(SPAWNER, false);

		for (BooleanProperty booleanproperty : SLOT_OCCUPIED_PROPERTIES) {
			blockstate = blockstate.setValue(booleanproperty, false);
		}

		this.registerDefaultState(blockstate);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder.add(SPAWNER));
	}

	@Override
	public boolean onCaughtFire(BlockState state, Level level, BlockPos pos, @Nullable Direction direction, @Nullable LivingEntity igniter, ItemStack ignitionItem) {
		if (level.getBlockState(pos).getValue(SPAWNER) && level instanceof ServerLevel serverLevel && level.getBlockEntity(pos) instanceof ChiseledCanopyShelfBlockEntity shelf) {
			for (int i = 0; i < ChiseledCanopyShelfBlock.SLOT_OCCUPIED_PROPERTIES.size(); i++) {
				BooleanProperty property = ChiseledCanopyShelfBlock.SLOT_OCCUPIED_PROPERTIES.get(i);
				if (state.hasProperty(property) && state.getValue(property)) {
					shelf.getSpawner().attemptSpawnTome(i, serverLevel, pos, true, igniter, 5);
				}
			}
			return level.destroyBlock(pos, false);
		}
		return super.onCaughtFire(state, level, pos, direction, igniter, ignitionItem);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult result) {
		//always allow spawn eggs to be clicked so spawns can be set
		if (level.getBlockEntity(pos) instanceof ChiseledCanopyShelfBlockEntity shelf && stack.getItem() instanceof SpawnEggItem) {
			if (state.getValue(SPAWNER)) {
				if (this.changesSpawnType(shelf, stack)) {
					level.playSound(null, pos, TFSounds.BOOKSHELF_CONVERTS.get(), SoundSource.BLOCKS, 0.35F, 0.6F + level.getRandom().nextFloat() * 0.4F);
				}
				if (!level.isClientSide()) {
					OptionalInt hitSlot = this.getHitSlot(result, state.getValue(HorizontalDirectionalBlock.FACING));
					if (hitSlot.isPresent() && !state.getValue(SLOT_OCCUPIED_PROPERTIES.get(hitSlot.getAsInt()))) {
						shelf.setItem(hitSlot.getAsInt(), new ItemStack(Items.BOOK));
					}
				}
				return InteractionResult.PASS;
			}
			//dont swing our hand if the shelf is empty
			if (shelf.isEmpty()) {
				return InteractionResult.CONSUME;
			}
			level.playSound(null, pos, TFSounds.BOOKSHELF_CONVERTS.get(), SoundSource.BLOCKS, 0.35F, 0.6F + level.getRandom().nextFloat() * 0.4F);
			return InteractionResult.PASS;
		}
		if (state.getValue(SPAWNER))
			return InteractionResult.FAIL;
		return super.useItemOn(stack, state, level, pos, player, hand, result);
	}

	private boolean changesSpawnType(ChiseledCanopyShelfBlockEntity shelf, ItemStack stack) {
		EntityType<?> eggType = TypedEntityData.getType(stack);
		if (eggType == null) {
			return false;
		}
		SpawnData data = shelf.getSpawner().getNextSpawnData();
		if (data == null) {
			return true;
		}
		return !data.entityToSpawn().getStringOr("id", "").equals(BuiltInRegistries.ENTITY_TYPE.getKey(eggType).toString());
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult result) {
		if (state.getValue(SPAWNER))
			return InteractionResult.FAIL;
		return super.useWithoutItem(state, level, pos, player, result);
	}

	@Override
	public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack destroyedWith) {
		if (state.getValue(SPAWNER)) {
			level.playSound(null, pos, TFSounds.DEATH_TOME_DEATH.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
			ParticlePacket particlePacket = new ParticlePacket();
			for (int i = 0; i < 20; ++i) {
				particlePacket.queueParticle(ParticleTypes.POOF, false, false,
					(double) pos.getX() + 0.5D + level.getRandom().nextGaussian() * 0.02D * level.getRandom().nextGaussian(),
					(double) pos.getY() + level.getRandom().nextGaussian() * 0.02D * level.getRandom().nextGaussian(),
					(double) pos.getZ() + 0.5D + level.getRandom().nextGaussian() * 0.02D * level.getRandom().nextGaussian(),
					0.15F * level.getRandom().nextGaussian(), 0.15F * level.getRandom().nextGaussian(), 0.15F * level.getRandom().nextGaussian());
			}
			PacketDistributor.sendToPlayersNear(level, null, pos.getX(), pos.getY(), pos.getZ(), 32.0D, particlePacket);
		}
		super.playerDestroy(level, player, pos, state, blockEntity, destroyedWith);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new ChiseledCanopyShelfBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return createTickerHelper(type, TFBlockEntities.CHISELED_CANOPY_BOOKSHELF.get(), ChiseledCanopyShelfBlockEntity::tick);
	}
}
