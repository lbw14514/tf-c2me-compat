package com.wuyulbw.tfc2mecompat.gen;

import com.wuyulbw.tfc2mecompat.ast.BeardBoxNode;
import net.minecraft.world.level.levelgen.Beardifier;

/**
 * Java-side reference implementation of TF's BoxDensityFunction.compute,
 * replicated 1:1 (calls the same vanilla Beardifier statics). Used verbatim by
 * the JVM bytecode emitter; the OpenCL emitter emits an equivalent inlined C
 * version of this logic.
 */
public final class BeardBoxMath {

	// 发射器压栈的是枚举 ordinal 这里按枚举顺序取回 避免每次调用都 values() 拷贝
	private static final BeardBoxNode.Kind[] KINDS = BeardBoxNode.Kind.values();

	private BeardBoxMath() {
	}

	public static double compute(BeardBoxNode node, int blockX, int blockY, int blockZ) {
		return compute(node.kind.ordinal(), node.minX, node.minY, node.minZ, node.maxX, node.maxY, node.maxZ,
				blockX, blockY, blockZ, node.minValue, node.maxValue);
	}

	/** 与发射器的 COMPUTE_DESC 一一对应的展开版本 参数顺序不能改 */
	public static double compute(int kind, int minX, int minY, int minZ, int maxX, int maxY, int maxZ,
			int blockX, int blockY, int blockZ, double minValue, double maxValue) {
		BeardBoxNode.Kind kindEnum = KINDS[kind];
		int xDist = Math.max(0, Math.max(minX - blockX, blockX - maxX));
		int zDist = Math.max(0, Math.max(minZ - blockZ, blockZ - maxZ));

		int distAboveBottom = blockY - minY;
		int yDist = switch (kindEnum) {
			case BURY, BEARD_THIN -> distAboveBottom;
			case BEARD_BOX, ENCAPSULATE -> Math.max(0, Math.max(minY - blockY, blockY - maxY));
			default -> 0;
		};

		double densityValue = switch (kindEnum) {
			case BURY -> Beardifier.getBuryContribution(xDist, yDist * 0.5, zDist);
			case BEARD_THIN, BEARD_BOX -> Beardifier.getBeardContribution(xDist, yDist, zDist, distAboveBottom) * 0.8;
			case ENCAPSULATE -> Beardifier.getBuryContribution(xDist * 0.5, yDist * 0.5, zDist * 0.5) * 0.8;
			default -> 0;
		};

		return Math.clamp(densityValue, minValue, maxValue);
	}
}
