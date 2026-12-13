package twilightforest.world.components.carver;

import net.minecraft.core.HolderSet;
import net.minecraft.core.SectionPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarverOutput;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.neoforged.neoforge.common.Tags;
import org.apache.commons.lang3.mutable.MutableBoolean;

public interface BranchingCaveCarver extends BlockAwareCarver {

	HeightProvider y();

	FloatProvider yScale();

	HolderSet<Block> replaceable();

	FloatProvider horizontalRadiusMultiplier();

	FloatProvider verticalRadiusMultiplier();

	FloatProvider floorLevel();

	boolean skipSource(ChunkPos sourceChunkPos);

	int caveCount(RandomSource random);

	boolean rollRoom(RandomSource random);

	@Override
	default boolean canReplaceBlock(BlockState state) {
		return !state.is(BlockTags.ICE) && !state.getFluidState().is(Tags.Fluids.WATER) && state.is(replaceable());
	}

	@Override
	default boolean carve(VerticalAnchor.Context context, RandomSource random, ChunkPos chunkPos, ChunkPos sourceChunkPos, CarverOutput output) {
		if (skipSource(sourceChunkPos))
			return false;

		if (output instanceof DeferredCarvingMask deferredCarvingMask) {
			deferredCarvingMask.defer(this, random.nextLong(), sourceChunkPos);
			return true;
		}

		BlockCarver blockCarver = output instanceof BlockCarver direct ? direct : new BlockCarver.Marking(output, context.minY() + 6);

		int i = SectionPos.sectionToBlockCoord(getRange() * 2 - 1);

		int caveCount = caveCount(random);

		for (int caveIndex = 0; caveIndex < caveCount; ++caveIndex) {
			double x = sourceChunkPos.getBlockX(random.nextInt(16));
			double y = y().sample(random, context);
			double z = sourceChunkPos.getBlockZ(random.nextInt(16));
			double horiz = horizontalRadiusMultiplier().sample(random);
			double vert = verticalRadiusMultiplier().sample(random);
			double floor = floorLevel().sample(random);
			CarveSkipChecker checker = (dX, dY, dZ, _) -> shouldSkip(dX, dY, dZ, floor);
			int tunnelCount = 1;
			if (rollRoom(random)) {
				double horizToVertRatio = yScale().sample(random);
				float radius = 1.0F + random.nextFloat() * 6.0F;
				createRoom(chunkPos, output, blockCarver, x, y, z, radius, horizToVertRatio, checker);
				tunnelCount += random.nextInt(4);
			}

			for (int tunnelIndex = 0; tunnelIndex < tunnelCount; ++tunnelIndex) {
				float randomRadian = random.nextFloat() * ((float) Math.PI * 2F);
				float randomPitch = (random.nextFloat() - 0.5F) / 4.0F;
				float thickness = getThickness(random);
				int branchCount = i - random.nextInt(i / 4);

				createTunnel(context, chunkPos, output, blockCarver, random.nextLong(), x, y, z, horiz, vert, thickness, randomRadian, randomPitch, 0, branchCount, 1.0D, checker);
			}
		}

		return true;
	}

	private float getThickness(RandomSource rand) {
		float f = rand.nextFloat() * 2.0F + rand.nextFloat();
		if (rand.nextInt(10) == 0) {
			f *= rand.nextFloat() * rand.nextFloat() * 3.0F + 1.0F;
		}

		return f;
	}

	private void createRoom(ChunkPos chunkPos, CarverOutput output, BlockCarver blockCarver, double posX, double posY, double posZ, float radius, double horizToVertRatio, CarveSkipChecker checker) {
		double d0 = 1.5D + (double) (Mth.sin(((float) Math.PI / 2F)) * radius);
		double d1 = d0 * horizToVertRatio;
		carveEllipsoid(chunkPos, output, blockCarver, posX, posY, posZ, d0, d1, checker);
	}

	private void createTunnel(VerticalAnchor.Context context, ChunkPos chunkPos, CarverOutput output, BlockCarver blockCarver, long seed, double posX, double posY, double posZ, double horizMult, double vertMult, float thickness, float yaw, float pitch, int branchIndex, int branchCount, double horizToVertRatio, CarveSkipChecker checker) {
		RandomSource random = RandomSource.create(seed);
		int i = random.nextInt(branchCount / 2) + branchCount / 4;
		boolean flag = random.nextInt(6) == 0;
		float f = 0.0F;
		float f1 = 0.0F;

		for (int j = branchIndex; j < branchCount; ++j) {
			double horizontalRadius = 1.5D + (double) (Mth.sin((float) Math.PI * (float) j / (float) branchCount) * thickness);
			double verticalRadius = horizontalRadius * horizToVertRatio;
			float f2 = Mth.cos(pitch);
			posX += Mth.cos(yaw) * f2;

			float yShift = Mth.sin(pitch);
			// If posY nears bedrock, "slow" its descent if marching downwards
			posY += yShift > 0 || posY + yShift > context.minY() + 10 ? yShift : yShift * 0.25f;

			posZ += Mth.sin(yaw) * f2;
			pitch = pitch * (flag ? 0.92F : 0.7F);
			pitch = pitch + f1 * 0.1F;
			yaw += f * 0.1F;
			f1 = f1 * 0.9F;
			f = f * 0.75F;
			f1 = f1 + (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2.0F;
			f = f + (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4.0F;
			if (j == i && thickness > 1.0F) {
				createTunnel(context, chunkPos, output, blockCarver, random.nextLong(), posX, posY, posZ, horizMult, vertMult, random.nextFloat() * 0.5F + 0.5F, yaw - ((float) Math.PI / 2F), pitch / 3.0F, j, branchCount, 1.0D, checker);
				createTunnel(context, chunkPos, output, blockCarver, random.nextLong(), posX, posY, posZ, horizMult, vertMult, random.nextFloat() * 0.5F + 0.5F, yaw + ((float) Math.PI / 2F), pitch / 3.0F, j, branchCount, 1.0D, checker);
				return;
			}

			if (random.nextInt(4) != 0) {
				if (!WorldCarver.canReach(chunkPos, posX, posZ, j, branchCount, thickness)) {
					return;
				}

				// Additional size-boosting to make wider & taller spherical rooms
				boolean shouldEnlargeSphere = posY > context.minY() + 12 && random.nextInt(48) == 0;
				float sizeMultiplier = shouldEnlargeSphere
					? random.nextFloat() * random.nextFloat() * 2f + 1
					: 1;

				double sphereHRadius = Math.min(horizontalRadius * horizMult * sizeMultiplier, 10);
				double sphereVRadius = verticalRadius * vertMult * sizeMultiplier;
				// If side-boosting is applied, then squish the sphere's edge-steeped floor into a dish
				double sphereVRadiusLimited = shouldEnlargeSphere ? Math.min(sphereVRadius, sphereHRadius * 0.65f) : sphereVRadius;

				carveEllipsoid(chunkPos, output, blockCarver, posX, posY, posZ, sphereHRadius, sphereVRadiusLimited, checker);
			}
		}

	}

	private void carveEllipsoid(ChunkPos chunkPos, CarverOutput output, BlockCarver blockCarver, double x, double y, double z, double horizontalRadius, double verticalRadius, CarveSkipChecker skipChecker) {
		double centerX = chunkPos.getMiddleBlockX();
		double centerZ = chunkPos.getMiddleBlockZ();
		double maxDelta = 16.0 + horizontalRadius * 2.0;
		if (Math.abs(x - centerX) > maxDelta || Math.abs(z - centerZ) > maxDelta)
			return;

		int chunkMinX = chunkPos.getMinBlockX();
		int chunkMinZ = chunkPos.getMinBlockZ();
		int minXIndex = Math.max(Mth.floor(x - horizontalRadius) - chunkMinX - 1, 0);
		int maxXIndex = Math.min(Mth.floor(x + horizontalRadius) - chunkMinX, 15);
		int minY = Math.max(Mth.floor(y - verticalRadius) - 1, output.minY());
		int maxY = Math.min(Mth.floor(y + verticalRadius) + 1, output.maxY());
		int minZIndex = Math.max(Mth.floor(z - horizontalRadius) - chunkMinZ - 1, 0);
		int maxZIndex = Math.min(Mth.floor(z + horizontalRadius) - chunkMinZ, 15);

		for (int xIndex = minXIndex; xIndex <= maxXIndex; xIndex++) {
			double xd = (chunkPos.getBlockX(xIndex) + 0.5 - x) / horizontalRadius;

			for (int zIndex = minZIndex; zIndex <= maxZIndex; zIndex++) {
				double zd = (chunkPos.getBlockZ(zIndex) + 0.5 - z) / horizontalRadius;
				if (xd * xd + zd * zd >= 1.0)
					continue;

				MutableBoolean isSurface = new MutableBoolean(false);

				for (int worldY = maxY; worldY > minY; worldY--) {
					double yd = (worldY - 0.5 - y) / verticalRadius;
					if (!skipChecker.shouldSkip(xd, yd, zd, worldY))
						blockCarver.carve(xIndex, worldY, zIndex, isSurface);
				}
			}
		}
	}

	private boolean shouldSkip(double posX, double posY, double posZ, double minY) {
		if (posY <= minY) {
			return true;
		} else {
			return posX * posX + posY * posY + posZ * posZ >= 1.0D;
		}
	}
}
