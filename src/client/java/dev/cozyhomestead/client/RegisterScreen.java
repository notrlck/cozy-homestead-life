package dev.cozyhomestead.client;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.network.OpenRegisterPayload;
import dev.cozyhomestead.shop.Sale;
import dev.cozyhomestead.shop.ShopLedgerData;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** The Tip Register's sales history. The coins inside went to the Wallet when it was opened. */
public class RegisterScreen extends Screen {
	private static final int PANEL_W = 300;
	private static final int PANEL_H = 206;
	private static final int ROWS = 8;
	private static final int ROW = 13;

	private final OpenRegisterPayload data;
	private int page;
	private Button newer;
	private Button older;

	public RegisterScreen(OpenRegisterPayload data) {
		super(Component.translatable("screen.cozyhomestead.register.title"));
		this.data = data;
	}

	private List<Sale> sales() {
		return this.minecraft.player == null
				? List.of()
				: this.minecraft.player.getAttachedOrCreate(HomesteadAttachments.SALES_HISTORY);
	}

	@Override
	protected void init() {
		int left = (this.width - PANEL_W) / 2;
		int buttonY = (this.height - PANEL_H) / 2 + PANEL_H - 26;
		newer = addRenderableWidget(Button.builder(
				Component.translatable("screen.cozyhomestead.register.newer"), btn -> turnPage(-1))
				.bounds(left + 12, buttonY, 70, 20).build());
		older = addRenderableWidget(Button.builder(
				Component.translatable("screen.cozyhomestead.register.older"), btn -> turnPage(1))
				.bounds(left + 86, buttonY, 70, 20).build());
		addRenderableWidget(Button.builder(Component.translatable("gui.done"), btn -> onClose())
				.bounds(left + PANEL_W - 92, buttonY, 80, 20).build());
		turnPage(0);
	}

	private void turnPage(int step) {
		int lastPage = Math.max(0, (sales().size() - 1) / ROWS);
		page = Math.clamp(page + step, 0, lastPage);
		newer.active = page > 0;
		older.active = page < lastPage;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		int left = (this.width - PANEL_W) / 2;
		int top = (this.height - PANEL_H) / 2;
		int x = left + 12;
		graphics.fill(left, top, left + PANEL_W, top + PANEL_H, 0xEE261E18);
		graphics.outline(left, top, PANEL_W, PANEL_H, 0xFFD9AE6E);
		graphics.text(this.font, this.title, x, top + 9, 0xFFFFE9C6, true);
		graphics.text(this.font, data.collected() > 0
				? Component.translatable("message.cozyhomestead.register.withdrawn", data.collected())
				: Component.translatable("screen.cozyhomestead.register.nothing"), x, top + 24, 0xFFFFD866, false);
		if (this.minecraft.player != null) {
			ShopLedgerData ledger = this.minecraft.player.getAttachedOrCreate(HomesteadAttachments.SHOP_LEDGER);
			graphics.text(this.font, Component.translatable("screen.cozyhomestead.register.totals",
					ledger.totalItemsSold(), ledger.totalCoinsEarned(), data.lifetimeTips()), x, top + 37, 0xFFD9C7B2, false);
		}

		int headerY = top + 54;
		graphics.text(this.font, Component.translatable("screen.cozyhomestead.register.day"), x, headerY, 0xFFF5CF6B, false);
		graphics.text(this.font, Component.translatable("screen.cozyhomestead.register.item"), x + 34, headerY, 0xFFF5CF6B, false);
		graphics.text(this.font, Component.translatable("screen.cozyhomestead.register.customer"), x + 158, headerY, 0xFFF5CF6B, false);
		graphics.text(this.font, Component.translatable("screen.cozyhomestead.register.coins"), x + 236, headerY, 0xFFF5CF6B, false);
		graphics.fill(x, headerY + 10, left + PANEL_W - 12, headerY + 11, 0xFF7A5B3E);

		List<Sale> sales = sales();
		if (sales.isEmpty()) {
			graphics.text(this.font, Component.translatable("screen.cozyhomestead.register.no_sales"), x, headerY + 16, 0xFF8A7A6A, false);
		}
		for (int i = 0; i < ROWS && page * ROWS + i < sales.size(); i++) {
			Sale sale = sales.get(page * ROWS + i);
			int rowY = headerY + 15 + i * ROW;
			graphics.text(this.font, Integer.toString(sale.day()), x, rowY, 0xFFB9A792, false);
			graphics.text(this.font, this.font.plainSubstrByWidth(sale.item(), 120), x + 34, rowY, 0xFFEAE0D5, false);
			graphics.text(this.font, this.font.plainSubstrByWidth(sale.customer(), 74), x + 158, rowY, 0xFFEAE0D5, false);
			graphics.text(this.font, sale.tip() > 0 ? sale.price() + " +" + sale.tip() : Integer.toString(sale.price()),
					x + 236, rowY, 0xFFFFD866, false);
		}
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}
}
