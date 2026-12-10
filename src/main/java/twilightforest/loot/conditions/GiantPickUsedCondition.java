package twilightforest.loot.conditions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import twilightforest.components.entity.GiantPickaxeMiningAttachment;
import twilightforest.init.TFDataAttachments;

import java.util.Set;

public record GiantPickUsedCondition(LootContext.EntityTarget target) implements LootItemCondition.ContextUser {

	public static final MapCodec<GiantPickUsedCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(LootContext.EntityTarget.CODEC.fieldOf("entity").forGetter(o -> o.target)).apply(instance, GiantPickUsedCondition::new));

	@Override
	public MapCodec<? extends ContextUser> codec() {
		return CODEC;
	}

	@Override
	public Set<ContextKey<?>> requiredContextParams() {
		return Set.of(this.target.contextParam());
	}

	@Override
	public boolean test(LootContext context) {
		if (context.getOptional(this.target.contextParam()) instanceof Player player) {
			GiantPickaxeMiningAttachment attachment = player.getData(TFDataAttachments.GIANT_PICKAXE_MINING);
			return player.level().getGameTime() == attachment.getMining() && attachment.canMakeGiantBlock();
		}
		return false;
	}

	@Override
	public void validate(ValidationContext validationContext) {
	}

	public static LootItemCondition.Builder builder(LootContext.EntityTarget target) {
		return () -> new GiantPickUsedCondition(target);
	}
}