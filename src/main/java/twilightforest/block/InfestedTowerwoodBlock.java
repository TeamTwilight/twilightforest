package twilightforest.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import org.jspecify.annotations.Nullable;
import twilightforest.entity.monster.TowerwoodBorer;
import twilightforest.init.TFEntities;

public class InfestedTowerwoodBlock extends Block {

	public InfestedTowerwoodBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropExperience, @Nullable Entity breaker) {
		super.spawnAfterBreak(state, level, pos, tool, dropExperience, breaker);
		if (level.getGameRules().get(GameRules.BLOCK_DROPS) && !EnchantmentHelper.hasTag(tool, EnchantmentTags.PREVENTS_INFESTED_SPAWNS)) {
			TowerwoodBorer termite = TFEntities.TOWERWOOD_BORER.get().create(level, EntitySpawnReason.TRIGGERED);
			termite.snapTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
			level.addFreshEntity(termite);
			termite.spawnAnim();
		}
	}
}
