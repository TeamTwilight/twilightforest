package twilightforest.block;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import org.jspecify.annotations.Nullable;
import twilightforest.init.TFBlocks;
import twilightforest.init.TFItems;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class UberousSoilBlock extends Block implements BonemealableBlock {

	protected static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 15.0D, 16.0D);

	public UberousSoilBlock(Properties properties) {
		super(properties);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Nullable
	@Override
	@SuppressWarnings("deprecation")
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		BlockState state = ctx.getLevel().getBlockState(ctx.getClickedPos().above());
		return state.isSolid() && !(state.getBlock() instanceof BonemealableBlock && !state.is(this)) ? Blocks.DIRT.defaultBlockState() : super.getStateForPlacement(ctx);
	}

	@Override
	public TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos soilPosition, Direction facing, BlockState plant) {
		if (facing.getAxis() != Direction.Axis.Y)
			return TriState.FALSE;
		if (plant.is(BlockTags.CROPS))
			return TriState.TRUE;
		return super.canSustainPlant(state, level, soilPosition, facing, plant);
	}

	@Override
	public void onPlace(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
		if (!newState.is(state.getBlock()) && !level.getBlockState(pos.above()).isAir())
			level.scheduleTick(pos, this, 1);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
		if (directionToNeighbour.getAxis() == Direction.Axis.Y) {
			ticks.scheduleTick(pos, this, 1);
		}
		return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
	}

	@Override
	@SuppressWarnings("deprecation")
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		BlockPos abovePos = pos.above();
		BlockState above = level.getBlockState(abovePos);
		if (above.getBlock() instanceof BonemealableBlock bonemealableBlock && !above.is(this)) {
			growAbove(state, level, pos, abovePos, above, bonemealableBlock);
			return;
		}
		if (above.isSolid()) {
			turnToDirt(state, level, pos);
			return;
		}

		BlockPos belowPos = pos.below();
		if (!(level.getBlockState(belowPos).getBlock() instanceof BonemealableBlock))
			return;

		level.setBlockAndUpdate(pos, pushEntitiesUp(state, Blocks.DIRT.defaultBlockState(), level, pos));
		scheduleBonemeal(level, belowPos);
	}

	// [VanillaCopy] from FarmlandBlock
	private void turnToDirt(BlockState state, Level level, BlockPos pos) {
		BlockState newState = pushEntitiesUp(state, Blocks.DIRT.defaultBlockState(), level, pos);
		level.setBlockAndUpdate(pos, newState);
		level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(null, newState));
	}

	private void growAbove(BlockState state, ServerLevel level, BlockPos pos, BlockPos abovePos, BlockState above, BonemealableBlock bonemealableBlock) {
		BlockState newState = Blocks.DIRT.defaultBlockState();

		if (above.is(BlockTags.CROPS))
			newState = Blocks.FARMLAND.defaultBlockState().setValue(FarmlandBlock.MOISTURE, 7);
		else if (bonemealableBlock instanceof MushroomBlock)
			newState = Blocks.MYCELIUM.defaultBlockState();
		else if (bonemealableBlock instanceof BushBlock)
			newState = Blocks.GRASS_BLOCK.defaultBlockState();
		else if (bonemealableBlock instanceof BonemealableFeaturePlacerBlock mossBlock)
			newState = mossBlock.defaultBlockState();

		//The block must be set to a new one before we attempt to bonemeal the plant, otherwise, we can end up with an infinite block update loop
		//For example, if we try to grow a mushroom but there isn't enough room for it to grow. (For some reason mushroom code does a block update when failing to grow)
		level.setBlockAndUpdate(pos, pushEntitiesUp(state, newState, level, pos));

		if (bonemealableBlock instanceof MushgloomBlock mushgloomBlock) {
			//This seems a bit hacky, but it's the easiest way of letting the mushgloom only be grown by uberous soil
			//If we make it growable by bonemeal as well, just delete this if statement and update the appropriate method inside the mushgloom class
			mushgloomBlock.growMushroom(level, abovePos, above, level.getRandom());
			level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, abovePos, 15); // Bonemeal particles
			return;
		}

		scheduleBonemeal(level, abovePos);
	}

	private void scheduleBonemeal(ServerLevel level, BlockPos target) {
		MinecraftServer server = level.getServer();
		FakePlayer fakePlayer = FakePlayerFactory.getMinecraft(level);
		server.schedule(new TickTask(server.getTickCount(), () -> {
			//We need to use a tick task so that plants that grow into tall variants don't just break upon growth
			for (int i = 0; i < 15; i++)
				BoneMealItem.applyBonemeal(new ItemStack(Items.BONE_MEAL), level, target, fakePlayer);
		}));
		level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, target, 15); // Bonemeal particles
	}

	@Override
	protected boolean useShapeForLightOcclusion(BlockState state) {
		return true;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
		if (level.isClientSide() && rand.nextInt(5) == 0) {
			if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.isHolding(TFItems.MAGIC_BEANS.get())) {
				for (int i = 0; i < 2; i++) {
					level.addParticle(ParticleTypes.HAPPY_VILLAGER, pos.getX() + rand.nextDouble(), pos.getY() + 1.25D, pos.getZ() + rand.nextDouble(), 0.0D, 0.0D, 0.0D);
				}
			}
		}
	}

	@Override
	@SuppressWarnings("deprecation")
	//check each side of the block, as well as above and below each of those positions for valid spots
	public boolean isValidBonemealTarget(LevelReader levelReader, BlockPos blockPos, BlockState blockState, BonemealSource bonemealSource) {
		for (Direction dir : Direction.values()) {
			if (dir != Direction.UP && dir != Direction.DOWN) {
				BlockState blockAt = levelReader.getBlockState(blockPos.relative(dir));
				if (
					!levelReader.getBlockState(blockPos.relative(dir).above()).isSolid() &&
						(blockAt.is(BlockTags.SUBSTRATE_OVERWORLD) || blockAt.is(Blocks.FARMLAND)) &&
						!blockAt.is(TFBlocks.UBEROUS_SOIL)) {
					return true;

				} else if (
					!levelReader.getBlockState(blockPos.relative(dir).above().above()).isSolid() &&
						(levelReader.getBlockState(blockPos.relative(dir).above()).is(BlockTags.SUBSTRATE_OVERWORLD) || levelReader.getBlockState(blockPos.relative(dir).above()).is(Blocks.FARMLAND)) &&
						!levelReader.getBlockState(blockPos.relative(dir).above()).is(TFBlocks.UBEROUS_SOIL)) {
					return true;

				} else if (
					!levelReader.getBlockState(blockPos.relative(dir)).isSolid() &&
						(levelReader.getBlockState(blockPos.relative(dir).below()).is(BlockTags.SUBSTRATE_OVERWORLD) || levelReader.getBlockState(blockPos.relative(dir).below()).is(Blocks.FARMLAND)) &&
						!levelReader.getBlockState(blockPos.relative(dir).below()).is(TFBlocks.UBEROUS_SOIL)) {
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public boolean isBonemealSuccess(Level level, RandomSource randomSource, BlockPos blockPos, BlockState blockState, BonemealSource bonemealSource) {
		return true;
	}

	@Override
	@SuppressWarnings("deprecation")
	//check each side of the block, as well as above and below each of those positions to check for a place to put a block
	//the above and below checks allow the patch to jump to a new y level, makes spreading easier
	public void performBonemeal(ServerLevel serverLevel, RandomSource randomSource, BlockPos blockPos, BlockState blockState, BonemealSource bonemealSource) {
		List<Direction> directions = Arrays.asList(Direction.values());
		Collections.shuffle(directions);
		for (Direction dir : directions) {
			if (dir != Direction.UP && dir != Direction.DOWN) {
				BlockState blockAt = serverLevel.getBlockState(blockPos.relative(dir));
				if (
					!serverLevel.getBlockState(blockPos.relative(dir).above()).isSolid() &&
						(blockAt.is(BlockTags.SUBSTRATE_OVERWORLD) || blockAt.is(Blocks.FARMLAND)) &&
						!blockAt.is(TFBlocks.UBEROUS_SOIL)) {

					this.spreadTo(serverLevel, blockPos.relative(dir));
					break;
				} else if (
					!serverLevel.getBlockState(blockPos.relative(dir).above().above()).isSolid() &&
						(serverLevel.getBlockState(blockPos.relative(dir).above()).is(BlockTags.SUBSTRATE_OVERWORLD) || serverLevel.getBlockState(blockPos.relative(dir).above()).is(Blocks.FARMLAND)) &&
						!serverLevel.getBlockState(blockPos.relative(dir).above()).is(TFBlocks.UBEROUS_SOIL)) {

					this.spreadTo(serverLevel, blockPos.relative(dir).above());
					break;
				} else if (
					!serverLevel.getBlockState(blockPos.relative(dir)).isSolid() &&
						(serverLevel.getBlockState(blockPos.relative(dir).below()).is(BlockTags.SUBSTRATE_OVERWORLD) || serverLevel.getBlockState(blockPos.relative(dir).below()).is(Blocks.FARMLAND)) &&
						!serverLevel.getBlockState(blockPos.relative(dir).below()).is(TFBlocks.UBEROUS_SOIL)) {

					this.spreadTo(serverLevel, blockPos.relative(dir).below());
					break;
				}
			}
		}
	}

	public void spreadTo(ServerLevel level, BlockPos pos) {
		level.setBlockAndUpdate(pos, this.defaultBlockState());
		if (!level.getBlockState(pos.above()).isAir())
			level.scheduleTick(pos, this, 1);
	}
}
