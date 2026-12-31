package dev.cozyhomestead;

import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HomesteadConstants {
	public static final String MOD_ID = "cozyhomestead";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private HomesteadConstants() {
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
