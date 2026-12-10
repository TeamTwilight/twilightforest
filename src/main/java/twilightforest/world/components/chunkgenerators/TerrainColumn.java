package twilightforest.world.components.chunkgenerators;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.doubles.Double2ObjectAVLTreeMap;
import it.unimi.dsi.fastutil.doubles.Double2ObjectMap;
import it.unimi.dsi.fastutil.doubles.Double2ObjectSortedMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryFixedCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.op.CacheFunction;
import twilightforest.util.Codecs;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.stream.Stream;

public final class TerrainColumn implements Comparable<TerrainColumn> {

	public static final Codec<TerrainColumn> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		RegistryFixedCodec.create(Registries.BIOME).fieldOf("key_biome").forGetter(o -> o.keyBiome),
		Codecs.doubleTreeCodec(Biome.CODEC).fieldOf("biome_layers").forGetter(o -> o.biomes),
		DensityFunction.CODEC.fieldOf("depth").forGetter(o -> o.noiseDepth),
		DensityFunction.CODEC.fieldOf("scale").forGetter(o -> o.noiseScale),
		DensityFunction.CODEC.fieldOf("weight").forGetter(o -> o.noiseWeight)
	).apply(instance, TerrainColumn::new));

	private final ResourceKey<Biome> resourceKey;
	private final Holder<Biome> keyBiome;
	private final Double2ObjectSortedMap<Holder<Biome>> biomes;

	private static final DfRewriteRule INLINE_UNCACHED = new DfRewriteRule() {
		@Override
		public DensityFunction rewrite(DensityFunction function) {
			function = DfRewriteRule.INLINE_REFERENCE.rewrite(function);
			return function instanceof CacheFunction(DensityFunction input) ? this.rewrite(input) : function.rewriteChildren(this);
		}
	};

	private final DensityFunction noiseDepth, noiseScale, noiseWeight;

	public TerrainColumn(Holder<Biome> keyBiome, Double2ObjectSortedMap<Holder<Biome>> biomes, DensityFunction noiseDepth, DensityFunction noiseScale, DensityFunction noiseWeight) {
		this.keyBiome = keyBiome;
		this.resourceKey = this.keyBiome.unwrapKey().get();
		this.biomes = biomes;
		this.noiseDepth = noiseDepth;
		this.noiseScale = noiseScale;
		this.noiseWeight = noiseWeight;

		if (this.biomes instanceof Double2ObjectAVLTreeMap<Holder<Biome>> treeMap)
			treeMap.defaultReturnValue(this.keyBiome);
	}

	public Stream<Holder<Biome>> getBiomes() {
		return this.biomes.double2ObjectEntrySet().stream().map(Map.Entry::getValue);
	}

	public void getBiomesDebug(BiConsumer<String, String> accumulator) {
		this.biomes.double2ObjectEntrySet()
			.stream()
			.forEach(e -> accumulator.accept(
				Double.toString(e.getDoubleKey()),
				e.getValue().unwrapKey().map(ResourceKey::identifier).map(Identifier::toString).orElse("NOT REFERENCED"))
			);
	}

	public boolean is(Holder<Biome> biome) {
		return this.keyBiome.value().equals(biome.value());
	}

	public boolean is(ResourceKey<Biome> biome) {
		return this.keyBiome.is(biome);
	}

	public Holder<Biome> getMainBiome() {
		return this.keyBiome;
	}

	public Holder<Biome> getBiome(int biomeElevationQuartile) {
		return this.reduce((a, b) -> {
			double aDelta = a.getDoubleKey() - biomeElevationQuartile;
			double bDelta = b.getDoubleKey() - biomeElevationQuartile;

			return Math.abs(aDelta) <= Math.abs(bDelta) ? a : b;
		}, this.keyBiome);
	}

	private Holder<Biome> reduce(BinaryOperator<Double2ObjectMap.Entry<Holder<Biome>>> reducer, Holder<Biome> other) {
		return this.biomes.double2ObjectEntrySet().stream().reduce(reducer).map(Map.Entry::getValue).orElse(other);
	}

	public Sampler compileSampler(DensityFunction.CompileContext context) {
		return new Sampler(
			INLINE_UNCACHED.rewrite(this.noiseDepth).compileSampler(context),
			INLINE_UNCACHED.rewrite(this.noiseScale).compileSampler(context),
			INLINE_UNCACHED.rewrite(this.noiseWeight).compileSampler(context)
		);
	}

	public record Sampler(DensitySampler depth, DensitySampler scale, DensitySampler weight) {
	}

	public ResourceKey<Biome> getResourceKey() {
		return this.resourceKey;
	}

	@Override
	public int compareTo(TerrainColumn o) {
		return this.resourceKey.identifier().compareTo(o.resourceKey.identifier());
	}
}
