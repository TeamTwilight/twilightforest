package twilightforest.loot.conditions;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jspecify.annotations.Nullable;
import twilightforest.config.TFConfig;

public class UncraftingTableEnabledCondition implements LootItemCondition {

	private static final UncraftingTableEnabledCondition INSTANCE = new UncraftingTableEnabledCondition();
	public static final MapCodec<UncraftingTableEnabledCondition> CODEC = MapCodec.unit(INSTANCE);

	@Override
	public MapCodec<? extends LootItemCondition> codec() {
		return CODEC;
	}

	@Override
	public boolean test(LootContext context) {
		return !TFConfig.disableEntireTable;
	}

	@Override
	public @Nullable Boolean constantValue(ConstantConditionEvaluationContext constantConditionEvaluationContext) {
		return null;
	}

	@Override
	public void validate(ValidationContext validationContext) {
	}

	public static LootItemCondition.Builder uncraftingTableEnabled() {
		return UncraftingTableEnabledCondition::new;
	}
}
