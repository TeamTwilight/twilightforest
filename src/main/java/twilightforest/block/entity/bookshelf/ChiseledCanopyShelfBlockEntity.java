package twilightforest.block.entity.bookshelf;

import com.mojang.datafixers.util.Either;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.Spawner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;
import twilightforest.block.ChiseledCanopyShelfBlock;
import twilightforest.init.TFBlockEntities;
import twilightforest.init.TFBlocks;

public class ChiseledCanopyShelfBlockEntity extends ChiseledBookShelfBlockEntity implements Spawner {

	private final BookshelfSpawner spawner = new BookshelfSpawner() {
		@Override
		public void broadcastEvent(Level level, BlockPos pos, int id) {
			level.blockEvent(pos, TFBlocks.CHISELED_CANOPY_BOOKSHELF.get(), id, 0);
		}

		@Override
		public void setNextSpawnData(@Nullable Level level, BlockPos pos, SpawnData data) {
			super.setNextSpawnData(level, pos, data);
			if (level != null) {
				BlockState blockstate = level.getBlockState(pos);
				level.sendBlockUpdated(pos, blockstate, blockstate, 4);
			}
		}

		@Override
		public Either<BlockEntity, Entity> getOwner() {
			return Either.left(ChiseledCanopyShelfBlockEntity.this);
		}
	};

	private final ShelfItemHandler itemHandler = new ShelfItemHandler();

	public ChiseledCanopyShelfBlockEntity(BlockPos pos, BlockState state) {
		super(pos, state);
	}

	@Override
	public boolean isValidBlockState(BlockState state) {
		return TFBlockEntities.CHISELED_CANOPY_BOOKSHELF.get().isValid(state);
	}

	public static void tick(Level level, BlockPos pos, BlockState state, ChiseledCanopyShelfBlockEntity te) {
		if (!level.isClientSide() && state.getValue(ChiseledCanopyShelfBlock.SPAWNER)) {
			te.spawner.serverTick((ServerLevel) level, pos, state);
		}
	}

	@Override
	public BlockEntityType<?> getType() {
		return TFBlockEntities.CHISELED_CANOPY_BOOKSHELF.get();
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.spawner.load(this.level, this.worldPosition, input);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		this.spawner.save(output);
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
		CompoundTag compoundtag = this.saveCustomOnly(registries);
		compoundtag.remove("SpawnPotentials");
		return compoundtag;
	}

	@Override
	public boolean triggerEvent(int id, int type) {
		return this.spawner.onEventTriggered(this.level, id) || super.triggerEvent(id, type);
	}

	@Override
	public void setEntityId(EntityType<?> type, RandomSource random) {
		this.spawner.setEntityId(type, this.level, random, this.worldPosition);
		if (this.level != null) {
			this.level.setBlockAndUpdate(this.worldPosition, this.getBlockState().setValue(ChiseledCanopyShelfBlock.SPAWNER, true));
		}
		this.setChanged();
	}

	// [VanillaCopy] SpawnerBlockEntity
	@Override
	public void setEntityData(TypedEntityData<EntityType<?>> data, RandomSource random) {
		this.spawner.setEntityData(data, this.level, random, this.worldPosition);
		this.setChanged();
	}

	public BookshelfSpawner getSpawner() {
		return this.spawner;
	}

	public ResourceHandler<ItemResource> getItemHandler() {
		return itemHandler;
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		if (this.getBlockState().getValue(ChiseledCanopyShelfBlock.SPAWNER))
			return ItemStack.EMPTY;
		return super.removeItem(slot, amount);
	}

	public ItemStack removeTomeFromSlot(int slot) {
		return super.removeItem(slot, 1);
	}

	@Override
	public boolean canTakeItem(Container target, int slot, ItemStack stack) {
		return !this.getBlockState().getValue(ChiseledCanopyShelfBlock.SPAWNER) && super.canTakeItem(target, slot, stack);
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return !this.getBlockState().getValue(ChiseledCanopyShelfBlock.SPAWNER) && super.canPlaceItem(slot, stack);
	}

	private class ShelfItemHandler extends ItemStacksResourceHandler {

		private ShelfItemHandler() {
			super(getContainerSize());
			stacks = getItems();
		}

		@Override
		public boolean isValid(int index, ItemResource resource) {
			return canPlaceItem(index, resource.toStack());
		}

		@Override
		protected int getCapacity(int index, ItemResource resource) {
			return getMaxStackSize();
		}

		@Override
		public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
			int inserted = super.insert(index, resource, amount, transaction);
			if (inserted > 0)
				onTransfer(index, inserted, transaction);
			return inserted;
		}

		@Override
		public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
			if (getBlockState().getValue(ChiseledCanopyShelfBlock.SPAWNER))
				return 0;
			int extracted = super.extract(index, resource, amount, transaction);
			if (extracted > 0)
				onTransfer(index, -extracted, transaction);
			return extracted;
		}

		@Override
		protected void onContentsChanged(int index, ItemStack previousContents) {
			setChanged();
		}
	}
}
