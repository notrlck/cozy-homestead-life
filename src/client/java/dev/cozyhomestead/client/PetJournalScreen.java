package dev.cozyhomestead.client;

import dev.cozyhomestead.network.OpenPetInspectPayload;
import dev.cozyhomestead.network.RequestCollaredCatsPayload;
import dev.cozyhomestead.network.RequestFamilyTreePayload;
import dev.cozyhomestead.pet.PetBonds;
import dev.cozyhomestead.pet.cat.CatTraining;
import dev.cozyhomestead.pet.cat.CatTrick;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Blaze3D Pet Journal inspection screen opened via the Pet Journal item.
 */
public class PetJournalScreen extends Screen {
	private static final int HAMSTER_PANEL_W = 236;
	/** Cats get a second column for their tricks and more buttons. */
	private static final int CAT_PANEL_W = 320;
	private static final int PANEL_H = 206;

	private final OpenPetInspectPayload data;
	private final int panelWidth;

	public PetJournalScreen(OpenPetInspectPayload data) {
		super(Component.translatable("screen.cozyhomestead.pet_journal.title"));
		this.data = data;
		this.panelWidth = data.isCat() ? CAT_PANEL_W : HAMSTER_PANEL_W;
	}

	@Override
	protected void init() {
		int left = (this.width - panelWidth) / 2;
		int buttonY = (this.height - PANEL_H) / 2 + PANEL_H - 26;
		if (!data.isCat()) {
			addButton("gui.done", left + (panelWidth - 80) / 2, buttonY, 80, this::onClose);
			return;
		}
		addButton("screen.cozyhomestead.breeds.title", left + 12, buttonY, 74,
				() -> this.minecraft.gui.setScreen(new BreedCollectionScreen(this)));
		addButton("screen.cozyhomestead.family.title", left + 90, buttonY, 74,
				() -> ClientPlayNetworking.send(new RequestFamilyTreePayload(data.entityId())));
		addButton("screen.cozyhomestead.find_cats.title", left + 168, buttonY, 80,
				() -> ClientPlayNetworking.send(RequestCollaredCatsPayload.INSTANCE));
		addButton("gui.done", left + 252, buttonY, 56, this::onClose);
	}

	private void addButton(String key, int x, int y, int buttonWidth, Runnable action) {
		addRenderableWidget(Button.builder(Component.translatable(key), btn -> action.run())
				.bounds(x, y, buttonWidth, 20)
				.build());
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		int left = (this.width - panelWidth) / 2;
		int top = (this.height - PANEL_H) / 2;

		graphics.fill(left, top, left + panelWidth, top + PANEL_H, 0xEE2B211A);
		graphics.outline(left, top, panelWidth, PANEL_H, 0xFFE2B778);

		// Translating a hamster coat name falls back to the name itself
		String variant = Component.translatable(data.variantLabel()).getString();
		graphics.text(this.font, data.petName() + "  [" + variant + "]", left + 12, top + 10, 0xFFFFE9C6, true);
		Component moodText = Component.translatable("screen.cozyhomestead.pet_journal.mood", Component.translatable(data.moodKey()));
		graphics.text(this.font, moodText, left + 12, top + 24, 0xFFD9C7B2, false);
		if (data.adoptedDay() != PetBonds.UNKNOWN_DAY) {
			graphics.text(this.font, Component.translatable("screen.cozyhomestead.pet.together", data.adoptedDay(), data.daysTogether()),
					left + 12, top + 37, 0xFFFFB7C8, false);
		}

		int x = left + 12;
		int y = top + 54;
		drawStatBar(graphics, x, y, "Hunger", data.hunger(), 0xFFE6A144);
		if (data.isCat()) {
			drawStatBar(graphics, x, y + 15, "Thirst", data.thirst(), 0xFF4FA8E0);
			drawStatBar(graphics, x, y + 30, "Bathroom", data.bladder(), 0xFFE8C25A);
			drawStatBar(graphics, x, y + 45, "Happiness", data.happiness(), 0xFF66CC66);
			drawStatBar(graphics, x, y + 60, "Cleanliness", data.thirdStat(), 0xFF6FCF97);
			drawStatBar(graphics, x, y + 75, "Affection", data.fourthStat(), 0xFFFF77AA);
			drawGrowth(graphics, left + panelWidth - 12, top + 24);
			drawTricks(graphics, left + 226, y);
		} else if (data.kind() == OpenPetInspectPayload.Kind.DOG) {
			drawStatBar(graphics, x, y + 15, "Thirst", data.thirst(), 0xFF4FA8E0);
			drawStatBar(graphics, x, y + 30, "Happiness", data.happiness(), 0xFF66CC66);
			drawStatBar(graphics, x, y + 45, "Cleanliness", data.thirdStat(), 0xFF6FCF97);
			drawStatBar(graphics, x, y + 60, "Affection", data.fourthStat(), 0xFFFF77AA);
		} else {
			drawStatBar(graphics, x, y + 15, "Happiness", data.happiness(), 0xFF66CC66);
			drawStatBar(graphics, x, y + 30, "Enclosure Bond", data.thirdStat(), 0xFF55BBEE);
			drawStatBar(graphics, x, y + 45, "Tamed", data.fourthStat(), 0xFFFF77AA);
		}

		if (data.ailmentKey().isEmpty()) {
			graphics.textWithWordWrap(this.font, Component.literal(tip()), x, top + 150, panelWidth - 24, 0xFFCCB89D, false);
		} else {
			graphics.textWithWordWrap(this.font, Component.translatable(
					"screen.cozyhomestead.pet_journal.sick",
					Component.translatable(data.ailmentKey()),
					Component.translatable(data.ailmentKey() + ".remedy")
			), x, top + 150, panelWidth - 24, 0xFFFF9A7A, false);
		}
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}

	private void drawGrowth(GuiGraphicsExtractor graphics, int right, int y) {
		Component stage = Component.translatable(data.stageKey());
		Component text = data.growthPercent() >= 100
				? stage
				: Component.translatable("screen.cozyhomestead.pet_journal.growing", stage, data.growthPercent());
		graphics.text(this.font, text, right - this.font.width(text), y, 0xFFF2C84B, false);
	}

	private void drawTricks(GuiGraphicsExtractor graphics, int x, int y) {
		graphics.text(this.font, Component.translatable("screen.cozyhomestead.pet_journal.tricks"), x, y, 0xFFFFE9C6, false);
		for (CatTrick trick : CatTrick.values()) {
			int progress = trick.ordinal() < data.trickProgress().size() ? data.trickProgress().get(trick.ordinal()) : 0;
			int rowY = y + 15 * (trick.ordinal() + 1);
			boolean learned = progress >= CatTraining.LEARNED;
			graphics.text(this.font, Component.translatable(trick.translationKey()), x, rowY, learned ? 0xFF6FCF97 : 0xFF8A7A6A, false);
			if (!learned && progress > 0) {
				String percent = progress + "%";
				graphics.text(this.font, percent, x + 82 - this.font.width(percent), rowY, 0xFFEFE4D6, false);
			}
		}
	}

	private String tip() {
		if (data.kind() == OpenPetInspectPayload.Kind.DOG) {
			return "Tip: Throw a Fetch Ball, go for a walk on a Lead, and brush your dog!";
		}
		if (!data.isCat()) {
			return "Tip: Place a Wheel beside the Cage & feed Veggie Treats!";
		}
		return data.walkCooldownSeconds() > 0
				? "Walk rest: " + data.walkCooldownSeconds() + "s remaining"
				: "Tip: Use Brush, Bowl, Fountain, Litter Box, or Harness Walk!";
	}

	private void drawStatBar(GuiGraphicsExtractor graphics, int x, int y, String label, int value, int color) {
		graphics.text(this.font, label, x, y, 0xFFEAE0D5, false);
		int barX = x + 84;
		int barW = 92;
		graphics.fill(barX, y + 1, barX + barW, y + 9, 0xFF42362C);
		int filled = Math.max(0, Math.min(barW, (value * barW) / 100));
		graphics.fill(barX, y + 1, barX + filled, y + 9, color);
		graphics.text(this.font, value + "%", barX + barW + 4, y, 0xFFFFFFFF, false);
	}
}
