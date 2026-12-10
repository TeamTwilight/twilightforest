package twilightforest.loot.conditions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.fml.ModList;
import org.jspecify.annotations.Nullable;

// Loot condition for checking if a mod exists.
public class ModExistsCondition implements LootItemCondition {

	public static final MapCodec<ModExistsCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("mod_id").forGetter(o -> o.modID)).apply(instance, ModExistsCondition::new));

	private final boolean exists;
	private final String modID;

	public ModExistsCondition(String modID) {
		this.exists = ModList.get().isLoaded(modID);
		this.modID = modID;
	}

	@Override
	public MapCodec<? extends LootItemCondition> codec() {
		return CODEC;
	}

	@Override
	public @Nullable Boolean constantValue(ConstantConditionEvaluationContext constantConditionEvaluationContext) {
		return this.exists;
	}

	@Override
	public boolean test(LootContext context) {
		return this.exists;
	}

	@Override
	public void validate(ValidationContext validationContext) {
	}

	public static LootItemCondition.Builder builder(String modid) {
		return () -> new ModExistsCondition(modid);
	}
}
