package dev.cozyhomestead.client;

import dev.cozyhomestead.network.OpenPetInspectPayload;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Blaze3D Pet Journal inspection screen opened via the Pet Journal item.
 */
public class PetJournalScreen extends Screen {
	private final OpenPetInspectPayload data;

	public PetJournalScreen(OpenPetInspectPayload data) {
		super(Component.translatable("screen.cozyhomestead.pet_journal.title"));
		this.data = data;
	}

	@Override
	protected void init() {
		int panelW = 220;
		int panelH = 166;
		int left = (this.width - panelW) / 2;
		int top = (this.height - panelH) / 2;
		addRenderableWidget(Button.builder(Component.translatable("gui.done"), btn -> onClose())
				.bounds(left + (panelW - 80) / 2, top + panelH - 26, 80, 20)
				.build());
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		int panelW = 220;
		int panelH = 166;
		int left = (this.width - panelW) / 2;
		int top = (this.height - panelH) / 2;

		graphics.fill(left, top, left + panelW, top + panelH, 0xEE2B211A);
		graphics.outline(left, top, panelW, panelH, 0xFFE2B778);

		graphics.text(this.font, data.petName() + "  [" + data.variantLabel() + "]", left + 12, top + 10, 0xFFFFE9C6, true);
		Component moodText = Component.translatable("screen.cozyhomestead.pet_journal.mood", Component.translatable(data.moodKey()));
		graphics.text(this.font, moodText, left + 12, top + 24, 0xFFD9C7B2, false);

		String thirdLabel = data.isCat() ? "Cleanliness" : "Enclosure Bond";
		String fourthLabel = data.isCat() ? "Affection" : "Tamed";
		drawStatBar(graphics, left + 12, top + 44, "Hunger", data.hunger(), 0xFFE6A144);
		drawStatBar(graphics, left + 12, top + 62, "Happiness", data.happiness(), 0xFF66CC66);
		drawStatBar(graphics, left + 12, top + 80, thirdLabel, data.thirdStat(), 0xFF55BBEE);
		drawStatBar(graphics, left + 12, top + 98, fourthLabel, data.fourthStat(), 0xFFFF77AA);

		String tip = data.isCat()
				? (data.walkCooldownSeconds() > 0
						? "Walk rest: " + data.walkCooldownSeconds() + "s remaining"
						: "Tip: Use Brush, Bowl, Litter Box, or Harness Walk!")
				: "Tip: Place a Wheel beside the Cage & feed Veggie Treats!";
		graphics.text(this.font, tip, left + 12, top + 120, 0xFFCCB89D, false);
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
