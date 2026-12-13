package twilightforest.asm.transformers.carver;

import net.neoforged.neoforgespi.transformation.ProcessorName;
import net.neoforged.neoforgespi.transformation.SimpleMethodProcessor;
import net.neoforged.neoforgespi.transformation.SimpleTransformationContext;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import twilightforest.asm.ASMUtil;

import java.util.Set;
/**
 * {@link twilightforest.asmhooks.WorldgenHooks#carvingMask}
 */
public class CustomWorldCarverTransformer extends SimpleMethodProcessor {

	@Override
	public ProcessorName name() {
		return ASMUtil.named("custom_world_carver_transformer");
	}

	@Override
	public void transform(MethodNode node, SimpleTransformationContext context) {
		ASMUtil.findMethodInstructions(
			node,
			Opcodes.INVOKESPECIAL,
			"net/minecraft/world/level/chunk/CarvingMask",
			"<init>",
			"(II)V"
		).forEach(target -> node.instructions.insert(
			target,
			ASMUtil.listOf(
				new MethodInsnNode(
					Opcodes.INVOKESTATIC,
					"twilightforest/asmhooks/WorldgenHooks",
					"carvingMask",
					"(Lnet/minecraft/world/level/chunk/CarvingMask;)Lnet/minecraft/world/level/chunk/CarvingMask;"
				)
			)
		));
	}

	@Override
	public Set<Target> targets() {
		return Set.of(new Target(
			"net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator",
			"generateCarvingMask",
			"(Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/world/level/levelgen/blending/Blender;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/server/level/WorldGenRegion;Lnet/minecraft/world/level/biome/NoiseBiomeResolver;Lnet/minecraft/world/level/LevelHeightAccessor;Lnet/minecraft/world/level/levelgen/VerticalAnchor$Context;)Lnet/minecraft/world/level/chunk/CarvingMask;"
		));
	}

}
