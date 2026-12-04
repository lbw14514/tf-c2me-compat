package com.wuyulbw.tfc2mecompat.gen;

import com.wuyulbw.tfc2mecompat.ast.BeardBoxNode;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 发射器压的描述符必须能落到 BeardBoxMath 上 这是 P1 那类错位的守门用例 */
class BeardBoxMathSignatureTest {

	private static String emitterDescriptor() throws Exception {
		Field field = BeardBoxNodeBytecodeEmitter.class.getDeclaredField("COMPUTE_DESC");
		field.setAccessible(true);
		return (String) field.get(null);
	}

	@Test
	void emitterDescriptorResolvesToComputeOverload() throws Exception {
		String descriptor = emitterDescriptor();
		MethodType signature = MethodType.fromMethodDescriptorString(descriptor, BeardBoxMath.class.getClassLoader());
		Method compute = BeardBoxMath.class.getDeclaredMethod("compute", signature.parameterArray());

		assertEquals(descriptor,
				MethodType.methodType(compute.getReturnType(), compute.getParameterTypes()).toMethodDescriptorString());
	}

	@Test
	void computeOverloadIsStatic() throws Exception {
		MethodType signature = MethodType.fromMethodDescriptorString(emitterDescriptor(), BeardBoxMath.class.getClassLoader());
		Method compute = BeardBoxMath.class.getDeclaredMethod("compute", signature.parameterArray());

		assertTrue(Modifier.isStatic(compute.getModifiers()));
	}

	@Test
	@EnabledIfSystemProperty(named = "tfc2me.fullRuntime", matches = "true",
			disabledReason = "要调原版 Beardifier 会触发整个原版注册表静态初始化 需要完整游戏运行时依赖")
	void expandedOverloadMatchesNodeOverload() {
		var node = new BeardBoxNode(BeardBoxNode.Kind.BEARD_THIN, 0, -20, 0, 10, 10, 10, -1.0, 1.0);

		double viaNode = BeardBoxMath.compute(node, 5, 0, 5);
		double viaArgs = BeardBoxMath.compute(node.kind.ordinal(), 0, -20, 0, 10, 10, 10, 5, 0, 5, -1.0, 1.0);

		assertEquals(viaNode, viaArgs);
	}
}
