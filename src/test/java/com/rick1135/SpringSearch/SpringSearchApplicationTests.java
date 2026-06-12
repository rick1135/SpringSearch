package com.rick1135.SpringSearch;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class SpringSearchApplicationTests {

	@Test
	void applicationMainMethodExists() {
		assertDoesNotThrow(() -> SpringSearchApplication.class.getDeclaredMethod("main", String[].class));
	}

}
