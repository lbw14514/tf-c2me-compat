package com.wuyulbw.tfc2mecompat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** c2me.toml 的段内改写 期望值全部手写 不拿实现反推 */
class OpenclFallbackEnablerTomlTest {

	@Test
	void appendsSectionWhenOpenclAccelMissing() {
		String content = "[other]\n\tfoo = \"bar\"\n";

		String patched = OpenclFallbackEnabler.setKey(content, "allowIncompatibilityFallback", "true");

		assertEquals(content + "\n[openclAccel]\n\tallowIncompatibilityFallback = true\n", patched);
	}

	@Test
	void replacesExistingKeyValue() {
		String content = "[openclAccel]\n\tallowIncompatibilityFallback = \"false\"\n\tallowGPUDevices = \"false\"\n";

		String patched = OpenclFallbackEnabler.setKey(content, "allowIncompatibilityFallback", "true");

		assertEquals("[openclAccel]\n\tallowIncompatibilityFallback = true\n\tallowGPUDevices = \"false\"\n", patched);
	}

	@Test
	void leavesSameNameKeyInOtherSectionAlone() {
		String content = "[other]\n\tallowIncompatibilityFallback = \"false\"\n\n[openclAccel]\n\tother = 1\n";

		String patched = OpenclFallbackEnabler.setKey(content, "allowIncompatibilityFallback", "true");

		assertEquals(content + "\tallowIncompatibilityFallback = true\n", patched);
	}

	@Test
	void insertsBeforeNextSectionWhenKeyMissing() {
		String content = "[openclAccel]\n\tother = 1\n\n[third]\n\tx = 2\n";

		String patched = OpenclFallbackEnabler.setKey(content, "allowGPUDevices", "true");

		assertEquals("[openclAccel]\n\tother = 1\n\n\tallowGPUDevices = true\n[third]\n\tx = 2\n", patched);
	}
}
