package dev.cozyhomestead.client;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.network.OpenMarketStallPayload;
import dev.cozyhomestead.network.SetStallPricePayload;
import dev.cozyhomestead.network.ToggleShopPayload;
import dev.cozyhomestead.shop.DemandCategory;
import dev.cozyhomestead.shop.ShopLedgerData;
import dev.cozyhomestead.shop.ShopLedgerItem;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Blaze3D Market Stall pricing & open/close control screen.
 */
public class MarketStallScreen extends Screen {
	private static final int PANEL_W = 246;
	private static final int PANEL_H = 204;

	private final OpenMarketStallPayload initial;
	private boolean open;
	private final List<Integer> prices;
	private Button openToggleButton;

	public MarketStallScreen(OpenMarketStallPayload payload) {
		super(Component.translatable("screen.cozyhomestead.market_stall.title"));
		this.initial = payload;
		this.open = payload.open();
		this.prices = new ArrayList<>(payload.slotPrices());
	}

	@Override
	protected void init() {
		int left = (this.width - PANEL_W) / 2;
		int top = (this.height - PANEL_H) / 2;

		openToggleButton = addRenderableWidget(Button.builder(openLabel(), btn -> {
			this.open = !this.open;
			btn.setMessage(openLabel());
			ClientPlayNetworking.send(new ToggleShopPayload(initial.pos(), this.open));
		}).bounds(left + 12, top + 24, 110, 20).build());

		for (int i = 0; i < prices.size(); i++) {
			final int slot = i;
			int rowY = top + 54 + i * 24;
			addRenderableWidget(Button.builder(Component.literal("-1"), btn -> adjustPrice(slot, -1))
					.bounds(left + 162, rowY, 24, 18)
					.build());
			addRenderableWidget(Button.builder(Component.literal("+1"), btn -> adjustPrice(slot, 1))
					.bounds(left + 190, rowY, 24, 18)
					.build());
			addRenderableWidget(Button.builder(Component.literal("+5"), btn -> adjustPrice(slot, 5))
					.bounds(left + 216, rowY, 22, 18)
					.build());
		}

		addRenderableWidget(Button.builder(Component.translatable("gui.done"), btn -> onClose())
				.bounds(left + (PANEL_W - 80) / 2, top + PANEL_H - 24, 80, 18)
				.build());
	}

	private Component openLabel() {
		return Component.translatable(open
				? "screen.cozyhomestead.market_stall.status_open"
				: "screen.cozyhomestead.market_stall.status_closed");
	}

	private void adjustPrice(int slot, int delta) {
		int next = Math.max(1, Math.min(999, prices.get(slot) + delta));
		prices.set(slot, next);
		ClientPlayNetworking.send(new SetStallPricePayload(initial.pos(), slot, next));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		int left = (this.width - PANEL_W) / 2;
		int top = (this.height - PANEL_H) / 2;

		graphics.fill(left, top, left + PANEL_W, top + PANEL_H, 0xEE261E18);
		graphics.outline(left, top, PANEL_W, PANEL_H, 0xFFD9AE6E);

		graphics.text(this.font, this.title, left + 12, top + 8, 0xFFFFE9C6, true);
		graphics.text(this.font, "Drawer Coins: " + initial.storedCoins(), left + 132, top + 30, 0xFFFFD866, false);

		for (int i = 0; i < prices.size(); i++) {
			int rowY = top + 59 + i * 24;
			String name = i < initial.slotNames().size() ? initial.slotNames().get(i) : "(Empty)";
			int count = i < initial.slotCounts().size() ? initial.slotCounts().get(i) : 0;
			String row = (i + 1) + ". " + name + (count > 0 ? " x" + count : "");
			if (row.length() > 21) {
				row = row.substring(0, 20) + "…";
			}
			graphics.text(this.font, row, left + 12, rowY, 0xFFEAE0D5, false);
			graphics.text(this.font, prices.get(i) + "c", left + 132, rowY, 0xFFFFD866, true);
		}

		DemandCategory featured = DemandCategory.byOrdinal(initial.featured());
		if (featured != null) {
			graphics.text(this.font, Component.translatable("screen.cozyhomestead.demand.today",
					Component.translatable(featured.translationKey())), left + 12, top + 153, 0xFF9AD98A, false);
		}
		if (this.minecraft.player != null) {
			ShopLedgerData ledger = this.minecraft.player.getAttachedOrCreate(HomesteadAttachments.SHOP_LEDGER);
			graphics.text(this.font, ShopLedgerItem.reputationLine(ledger), left + 12, top + 165, 0xFFF2C84B, false);
		}

		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}
}
