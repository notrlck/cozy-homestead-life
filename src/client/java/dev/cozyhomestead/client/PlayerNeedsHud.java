package dev.cozyhomestead.client;

import dev.cozyhomestead.HomesteadConfig;
import dev.cozyhomestead.HomesteadConstants;
import dev.cozyhomestead.home.CozyHome;
import dev.cozyhomestead.needs.PlayerNeeds;
import dev.cozyhomestead.needs.PlayerNeedsManager;
import dev.cozyhomestead.shop.CoinPurse;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

/**
 * Centered survival status bar above Health/Hunger showing Thirst, Bathroom, Hygiene, and Wallet coins together.
 * In creative mode only the Wallet pill is shown at the bottom-center above the hotbar.
 */
public final class PlayerNeedsHud {
	private static final Identifier THIRST_ICON = HomesteadConstants.id("textures/gui/need_thirst.png");
	private static final Identifier BLADDER_ICON = HomesteadConstants.id("textures/gui/need_bathroom.png");
	private static final Identifier HYGIENE_ICON = HomesteadConstants.id("textures/gui/need_hygiene.png");
	private static final Identifier COIN_ICON = HomesteadConstants.id("textures/item/homestead_coin.png");
	private static final Identifier COZY_HOME_ICON = HomesteadConstants.id("textures/gui/cozy_home.png");
	private static final int ICON_SIZE = 9;
	private static final int BAR_WIDTH = 18;
	private static final int SEGMENT_WIDTH = ICON_SIZE + 1 + BAR_WIDTH;
	private static final int SEGMENT_GAP = 4;
	private static final int LOW = 20;

	private PlayerNeedsHud() {
	}

	public static void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || client.player.isSpectator()) {
			return;
		}
		int coins = CoinPurse.count(client.player);
		String coinText = Integer.toString(coins);
		int coinTextWidth = client.font.width(coinText);
		int coinWidth = ICON_SIZE + 2 + coinTextWidth;

		if (client.player.getAbilities().instabuild || !HomesteadConfig.get().needsEnabled()) {
			int pillW = 4 + coinWidth + 4;
			int x = (graphics.guiWidth() - pillW) / 2;
			int y = graphics.guiHeight() - (client.player.getAbilities().instabuild ? 36 : 51);
			drawFrame(graphics, x, y, pillW);
			drawCoin(graphics, client, x + 4, y + 1, coinText);
			return;
		}

		PlayerNeeds needs = PlayerNeedsManager.get(client.player);
		int needsWidth = 3 * SEGMENT_WIDTH + 2 * SEGMENT_GAP;
		int dividerGap = 5;
		int totalWidth = 4 + needsWidth + dividerGap + coinWidth + 4;
		int startX = (graphics.guiWidth() - totalWidth) / 2;

		// Centered directly above Health & Hunger (y = guiHeight - 39); lift cleanly if Armor/Air/Mount bars are shown
		int y = graphics.guiHeight() - 51;
		if (client.player.getArmorValue() > 0
				|| client.player.getAirSupply() < client.player.getMaxAirSupply()
				|| client.player.getVehicle() instanceof LivingEntity) {
			y -= 10;
		}

		drawFrame(graphics, startX, y, totalWidth);
		if (CozyHome.isCozy(client.player)) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, COZY_HOME_ICON, startX - ICON_SIZE - 3, y + 1, 0.0f, 0.0f, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);
		}

		int cursor = startX + 4;
		drawNeedSegment(graphics, client, cursor, y + 1, THIRST_ICON, needs.thirst(), 0xFF4FA8E0);
		cursor += SEGMENT_WIDTH + SEGMENT_GAP;
		drawNeedSegment(graphics, client, cursor, y + 1, BLADDER_ICON, needs.bladder(), 0xFFE8C25A);
		cursor += SEGMENT_WIDTH + SEGMENT_GAP;
		drawNeedSegment(graphics, client, cursor, y + 1, HYGIENE_ICON, needs.hygiene(), 0xFF6FCF97);
		cursor += SEGMENT_WIDTH + 2;

		// Subtle vertical divider between needs and wallet coins
		graphics.fill(cursor, y + 2, cursor + 1, y + 9, 0x778C6B32);
		cursor += 3;

		drawCoin(graphics, client, cursor, y + 1, coinText);
	}

	private static void drawFrame(GuiGraphicsExtractor graphics, int x, int y, int width) {
		graphics.fill(x, y, x + width, y + 11, 0xB8241C16);
		graphics.fill(x, y, x + width, y + 1, 0x998C6B32);
	}

	private static void drawNeedSegment(
			GuiGraphicsExtractor graphics,
			Minecraft client,
			int x,
			int y,
			Identifier icon,
			int value,
			int color
	) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, icon, x, y, 0.0f, 0.0f, ICON_SIZE, ICON_SIZE, 16, 16);
		int barX = x + ICON_SIZE + 1;
		graphics.fill(barX - 1, y + 1, barX + BAR_WIDTH + 1, y + 8, 0xDD1A1410);
		boolean blinkOff = value <= LOW && client.player.tickCount / 10 % 2 == 0;
		int fill = value <= LOW ? (blinkOff ? 0xFF8C3B32 : 0xFFE0604F) : color;
		int filledWidth = value * BAR_WIDTH / PlayerNeeds.MAX;
		if (filledWidth > 0) {
			graphics.fill(barX, y + 2, barX + filledWidth, y + 7, fill);
		}
	}

	private static void drawCoin(GuiGraphicsExtractor graphics, Minecraft client, int x, int y, String label) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, COIN_ICON, x, y, 0.0f, 0.0f, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);
		graphics.text(client.font, label, x + ICON_SIZE + 2, y + 1, 0xFFFFD866, true);
	}
}
