package dev.cozyhomestead.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** The running game, the world of the current part, and the results so far. */
final class TestSession {
	final ClientGameTestContext game;
	TestSingleplayerContext world;
	/** Height of the first free block above the flat ground. */
	int y;
	int passed;
	int failed;

	TestSession(ClientGameTestContext game) {
		this.game = game;
	}

	/** The output format is read by scripts/run-gametests.sh. */
	void check(String name, boolean ok) {
		if (ok) {
			passed++;
		} else {
			failed++;
		}
		System.out.println("SMOKE " + (ok ? "PASS " : "FAIL ") + name);
	}
}
