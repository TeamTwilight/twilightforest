package twilightforest.client.init;

import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import twilightforest.TwilightForestMod;
import twilightforest.client.particle.*;
import twilightforest.init.TFParticleType;

public final class TFParticleProviders {

	public static final DependentDeferredRegister.ParticleProviders PARTICLE_PROVIDERS = DependentDeferredRegister.createParticleProviders(TwilightForestMod.ID);

	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> LARGE_FLAME = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.LARGE_FLAME, LargeFlameParticle.Factory::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> LEAF_RUNE = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.LEAF_RUNE, LeafRuneParticle.Factory::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> BOSS_TEAR = PARTICLE_PROVIDERS.registerProvider(TFParticleType.BOSS_TEAR, GhastTearParticle.Factory::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> GHAST_TRAP = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.GHAST_TRAP, GhastTrapParticle.Factory::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> PROTECTION = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.PROTECTION, ProtectionParticle.Factory::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> SNOW = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.SNOW, SnowParticle.Factory::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> SNOW_GUARDIAN = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.SNOW_GUARDIAN, SnowGuardianParticle.Factory::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> SNOW_WARNING = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.SNOW_WARNING, SnowWarningParticle.SimpleFactory::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> EXTENDED_SNOW_WARNING = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.EXTENDED_SNOW_WARNING, SnowWarningParticle.ExtendedFactory::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> ICE_BEAM = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.ICE_BEAM, IceBeamParticle.Factory::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> ANNIHILATE = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.ANNIHILATE, AnnihilateParticle.Factory::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> PERFECT_DODGE = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.PERFECT_DODGE, PerfectDodgeParticle.Provider::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> DOUBLE_JUMP = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.DOUBLE_JUMP, DoubleJumpParticle.Provider::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> HUGE_SMOKE = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.HUGE_SMOKE, SmokeScaleParticle.Factory::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> FIREFLY = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.FIREFLY, FireflyParticle.StationaryProvider::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> WANDERING_FIREFLY = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.WANDERING_FIREFLY, FireflyParticle.WanderingProvider::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> PARTICLE_SPAWNER_FIREFLY = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.PARTICLE_SPAWNER_FIREFLY, FireflyParticle.ParticleSpawnerProvider::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<ColorParticleOption>> FALLEN_LEAF = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.FALLEN_LEAF, LeafParticle.Factory::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> DIM_FLAME = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.DIM_FLAME, FlameParticle.SmallFlameProvider::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> OMINOUS_FLAME = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.OMINOUS_FLAME, FlameParticle.SmallFlameProvider::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> SORTING_PARTICLE = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.SORTING_PARTICLE, SortingParticle.Factory::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> TRANSFORMATION_PARTICLE = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.TRANSFORMATION_PARTICLE, TransformationParticle.Factory::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> LOG_CORE_PARTICLE = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.LOG_CORE_PARTICLE, LogCoreParticle.Factory::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> CLOUD_PUFF = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.CLOUD_PUFF, CloudPuffParticle.Factory::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> DRYING_RACK = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.DRYING_RACK, DryingRackParticle.Provider::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<ColorParticleOption>> MAGIC_EFFECT = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.MAGIC_EFFECT, MagicEffectParticle.Factory::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> ANGRY_LICH = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.ANGRY_LICH, AngryLichParticle.Factory::new);
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> TWILIGHT_ORB = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.TWILIGHT_ORB, sprite -> new CustomTextureParticle.Factory(sprite, true));
	public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> SHIELD_BREAK = PARTICLE_PROVIDERS.registerSpriteRegistration(TFParticleType.SHIELD_BREAK, CustomTextureParticle.ShieldBreak::new);
}
