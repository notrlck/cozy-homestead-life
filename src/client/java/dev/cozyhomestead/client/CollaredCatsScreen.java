package dev.cozyhomestead.client;

import dev.cozyhomestead.network.CollaredCatsPayload;
import dev.cozyhomestead.pet.cat.CollaredCat;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * "Find my cats": every collared cat with its position, or where it was last seen.
 */
public class CollaredCatsScreen extends Screen {
	private static final int PANEL_W = 320;
	private static final int PANEL_H = 206;
	private static final int ROWS = 6;
	private static final int ROW_H = 25;

	private final @Nullable Screen parent;
	private final List<CollaredCatsPayload.Entry> cats;
	private int page;

	public CollaredCatsScreen(@Nullable Screen parent, List<CollaredCatsPayload.Entry> cats) {
		super(Component.translatable("screen.cozyhomestead.find_cats.title"));
		this.parent = parent;
		this.cats = cats;
	}

	private int pages() {
		return Math.max(1, Math.ceilDiv(cats.size(), ROWS));
	}

	@Override
	protected void init() {
		int left = (this.width - PANEL_W) / 2;
		int buttonY = (this.height - PANEL_H) / 2 + PANEL_H - 24;
		addRenderableWidget(Button.builder(Component.translatable("gui.back"), btn -> onClose())
				.bounds(left + (PANEL_W - 80) / 2, buttonY, 80, 18)
				.build());
		if (pages() > 1) {
			addRenderableWidget(Button.builder(Component.literal("<"), btn -> page = Math.floorMod(page - 1, pages()))
					.bounds(left + 12, buttonY, 20, 18)
					.build());
			addRenderableWidget(Button.builder(Component.literal(">"), btn -> page = (page + 1) % pages())
					.bounds(left + PANEL_W - 32, buttonY, 20, 18)
					.build());
		}
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		int left = (this.width - PANEL_W) / 2;
		int top = (this.height - PANEL_H) / 2;
		graphics.fill(left, top, left + PANEL_W, top + PANEL_H, 0xEE2B211A);
		graphics.outline(left, top, PANEL_W, PANEL_H, 0xFFE2B778);
		graphics.text(this.font, this.title, left + 12, top + 9, 0xFFFFE9C6, true);
		if (cats.isEmpty()) {
			graphics.textWithWordWrap(this.font, Component.translatable("screen.cozyhomestead.find_cats.empty"),
					left + 12, top + 30, PANEL_W - 24, 0xFFD9C7B2, false);
		}
		int first = page * ROWS;
		for (int i = first; i < Math.min(cats.size(), first + ROWS); i++) {
			CollaredCatsPayload.Entry entry = cats.get(i);
			int y = top + 27 + (i - first) * ROW_H;
			String name = entry.cat().cat().displayName().getString();
			String breed = entry.cat().cat().breedName().getString();
			String label = entry.cat().cat().name().isEmpty() ? breed : name + " (" + breed + ")";
			graphics.text(this.font, this.font.plainSubstrByWidth(label, PANEL_W - 24), left + 12, y, entry.loaded() ? 0xFFFFE9C6 : 0xFF8A7A6A, false);
			graphics.text(this.font, this.font.plainSubstrByWidth(whereabouts(entry).getString(), PANEL_W - 32), left + 20, y + 10,
					entry.loaded() ? 0xFF6FCF97 : 0xFFD9C7B2, false);
		}
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}

	private Component whereabouts(CollaredCatsPayload.Entry entry) {
		CollaredCat cat = entry.cat();
		BlockPos pos = cat.pos().pos();
		boolean sameDimension = this.minecraft.player != null
				&& this.minecraft.player.level().dimension().equals(cat.pos().dimension());
		Component place = sameDimension
				? Component.translatable("screen.cozyhomestead.find_cats.position", pos.getX(), pos.getY(), pos.getZ(),
						Math.round(Math.sqrt(this.minecraft.player.blockPosition().distSqr(pos))))
				: Component.translatable("screen.cozyhomestead.find_cats.other_dimension", pos.getX(), pos.getY(), pos.getZ(),
						cat.pos().dimension().identifier().getPath().replace('_', ' '));
		return entry.loaded() ? place : Component.translatable("screen.cozyhomestead.find_cats.last_seen", cat.day(), place);
	}
}
