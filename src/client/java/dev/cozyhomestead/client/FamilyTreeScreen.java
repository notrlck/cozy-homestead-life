package dev.cozyhomestead.client;

import dev.cozyhomestead.network.FamilyTreePayload;
import dev.cozyhomestead.pet.cat.CatFamily;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * A cat's grandparents, parents, siblings, and kittens, opened from the Pet Care Journal.
 */
public class FamilyTreeScreen extends Screen {
	private static final int PANEL_W = 320;
	private static final int PANEL_H = 206;
	private static final int GRANDPARENT_W = 70;
	private static final int PARENT_W = 110;
	private static final int BOX_H = 23;
	private static final int LINE_COLOR = 0xFF7A5B3E;

	private final @Nullable Screen parent;
	private final FamilyTreePayload tree;

	public FamilyTreeScreen(@Nullable Screen parent, FamilyTreePayload tree) {
		super(Component.translatable("screen.cozyhomestead.family.title"));
		this.parent = parent;
		this.tree = tree;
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
		int center = left + PANEL_W / 2;
		graphics.fill(left, top, left + PANEL_W, top + PANEL_H, 0xEE2B211A);
		graphics.outline(left, top, PANEL_W, PANEL_H, 0xFFE2B778);
		graphics.text(this.font, this.title, left + 12, top + 9, 0xFFFFE9C6, true);
		Component generation = Component.translatable("screen.cozyhomestead.family.generation", tree.generation());
		graphics.text(this.font, generation, left + PANEL_W - 12 - this.font.width(generation), top + 9, 0xFFF2C84B, false);

		drawSide(graphics, center - 76, center, top, tree.mother(), "screen.cozyhomestead.family.mother");
		drawSide(graphics, center + 76, center, top, tree.father(), "screen.cozyhomestead.family.father");
		drawBox(graphics, center, top + 94, PARENT_W, Optional.of(tree.cat()), "", 0xFFF2C84B);

		drawRelatives(graphics, left + 12, top + 126, "screen.cozyhomestead.family.siblings", tree.siblings());
		drawRelatives(graphics, left + 12, top + 152, "screen.cozyhomestead.family.kittens", tree.children());
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}

	/** One parent with its own parents above, joined to the cat in the middle. */
	private void drawSide(GuiGraphicsExtractor graphics, int x, int center, int top, Optional<CatFamily.Parent> parent, String unknownKey) {
		int grandparentY = top + 24;
		int parentY = top + 59;
		int offset = GRANDPARENT_W / 2 + 2;
		int grandparentJoin = grandparentY + BOX_H + 6;
		graphics.fill(x - offset, grandparentY + BOX_H, x - offset + 1, grandparentJoin, LINE_COLOR);
		graphics.fill(x + offset, grandparentY + BOX_H, x + offset + 1, grandparentJoin, LINE_COLOR);
		graphics.fill(x - offset, grandparentJoin, x + offset + 1, grandparentJoin + 1, LINE_COLOR);
		graphics.fill(x, grandparentJoin, x + 1, parentY, LINE_COLOR);
		int parentJoin = parentY + BOX_H + 6;
		graphics.fill(x, parentY + BOX_H, x + 1, parentJoin, LINE_COLOR);
		graphics.fill(Math.min(x, center), parentJoin, Math.max(x, center) + 1, parentJoin + 1, LINE_COLOR);
		graphics.fill(center, parentJoin, center + 1, top + 94, LINE_COLOR);

		drawBox(graphics, x - offset, grandparentY, GRANDPARENT_W, parent.flatMap(CatFamily.Parent::mother),
				"screen.cozyhomestead.family.grandmother", LINE_COLOR);
		drawBox(graphics, x + offset, grandparentY, GRANDPARENT_W, parent.flatMap(CatFamily.Parent::father),
				"screen.cozyhomestead.family.grandfather", LINE_COLOR);
		drawBox(graphics, x, parentY, PARENT_W, parent.map(CatFamily.Parent::cat), unknownKey, 0xFFE2B778);
	}

	private void drawBox(GuiGraphicsExtractor graphics, int centerX, int y, int boxWidth, Optional<CatFamily.Kin> kin, String unknownKey, int border) {
		int x = centerX - boxWidth / 2;
		graphics.fill(x, y, x + boxWidth, y + BOX_H, 0xFF382B20);
		graphics.outline(x, y, boxWidth, BOX_H, border);
		if (kin.isEmpty()) {
			drawCentered(graphics, Component.translatable(unknownKey), centerX, y + 3, boxWidth, 0xFF8A7A6A);
			drawCentered(graphics, Component.translatable("screen.cozyhomestead.family.unknown"), centerX, y + 13, boxWidth, 0xFF8A7A6A);
		} else if (kin.get().name().isEmpty()) {
			drawCentered(graphics, kin.get().breedName(), centerX, y + 8, boxWidth, 0xFFEFE4D6);
		} else {
			drawCentered(graphics, kin.get().displayName(), centerX, y + 3, boxWidth, 0xFFFFE9C6);
			drawCentered(graphics, kin.get().breedName(), centerX, y + 13, boxWidth, 0xFFD9C7B2);
		}
	}

	private void drawCentered(GuiGraphicsExtractor graphics, Component text, int centerX, int y, int boxWidth, int color) {
		String fitted = text.getString();
		if (this.font.width(fitted) > boxWidth - 2) {
			fitted = this.font.plainSubstrByWidth(fitted, boxWidth - 2 - this.font.width("...")).stripTrailing() + "...";
		}
		graphics.text(this.font, fitted, centerX - this.font.width(fitted) / 2, y, color, false);
	}

	/** Up to two lines of names, ending with how many more there are. */
	private void drawRelatives(GuiGraphicsExtractor graphics, int x, int y, String key, List<CatFamily.Kin> relatives) {
		int shown = relatives.size();
		Component line = relativesLine(key, relatives, shown);
		while (shown > 1 && this.font.split(line, PANEL_W - 24).size() > 2) {
			line = relativesLine(key, relatives, --shown);
		}
		graphics.textWithWordWrap(this.font, line, x, y, PANEL_W - 24, 0xFFEFE4D6, false);
	}

	private static Component relativesLine(String key, List<CatFamily.Kin> relatives, int shown) {
		MutableComponent names = Component.empty();
		for (int i = 0; i < shown; i++) {
			names.append(i == 0 ? "" : ", ").append(relatives.get(i).displayName());
		}
		if (relatives.isEmpty()) {
			names.append(Component.translatable("screen.cozyhomestead.family.none_known"));
		} else if (shown < relatives.size()) {
			names.append(" +" + (relatives.size() - shown));
		}
		return Component.translatable(key, names);
	}
}
