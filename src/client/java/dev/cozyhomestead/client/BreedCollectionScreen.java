package dev.cozyhomestead.client;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.pet.cat.CatBreeds;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;

/**
 * Checklist of every collectible cat breed, opened from the Pet Care Journal.
 */
public class BreedCollectionScreen extends Screen {
	private static final int PANEL_W = 290;
	private static final int PANEL_H = 176;
	private static final int ROWS = 8;

	private final Screen parent;

	public BreedCollectionScreen(Screen parent) {
		super(Component.translatable("screen.cozyhomestead.breeds.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int left = (this.width - PANEL_W) / 2;
		int top = (this.height - PANEL_H) / 2;
		addRenderableWidget(Button.builder(Component.translatable("gui.back"), btn -> onClose())
				.bounds(left + (PANEL_W - 80) / 2, top + PANEL_H - 24, 80, 18)
				.build());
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

		List<Identifier> collected = this.minecraft.player == null
				? List.of()
				: this.minecraft.player.getAttachedOrCreate(HomesteadAttachments.CAT_BREEDS);
		graphics.text(this.font, this.title, left + 12, top + 9, 0xFFFFE9C6, true);
		Component progress = Component.translatable("screen.cozyhomestead.breeds.progress", collected.size(), CatBreeds.ALL.size());
		graphics.text(this.font, progress, left + PANEL_W - 12 - this.font.width(progress), top + 9, 0xFFF2C84B, false);

		for (int i = 0; i < CatBreeds.ALL.size(); i++) {
			CatBreeds.Breed breed = CatBreeds.ALL.get(i);
			boolean owned = collected.contains(breed.id());
			int x = left + 12 + (i / ROWS) * 138;
			int y = top + 28 + (i % ROWS) * 15;
			graphics.outline(x, y, 8, 8, 0xFF7A5B3E);
			if (owned) {
				graphics.fill(x + 2, y + 2, x + 6, y + 6, 0xFF6FCF97);
			}
			graphics.text(this.font, Component.translatable(breed.translationKey()), x + 13, y, owned ? 0xFFEFE4D6 : 0xFF8A7A6A, false);
		}
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}
}
