package dev.cozyhomestead.client;

import dev.cozyhomestead.pet.PetBonds;
import dev.cozyhomestead.pet.cat.CatCareHelper;
import dev.cozyhomestead.pet.cat.CatCareState;
import dev.cozyhomestead.pet.dog.DogCare;
import dev.cozyhomestead.pet.dog.DogCareState;
import dev.cozyhomestead.pet.hamster.HamsterEntity;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.wolf.Wolf;

/**
 * Compact Blaze3D HUD overlay displayed when sneaking while looking at a Cat or Hamster.
 * Routes all drawing strictly through {@link GuiGraphicsExtractor} (no raw OpenGL).
 */
public final class PetCareHudOverlay {
	private PetCareHudOverlay() {
	}

	public static void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || !client.player.isShiftKeyDown() || client.gui.screen() != null) {
			return;
		}
		Entity target = client.crosshairPickEntity;
		if (target instanceof Cat cat) {
			CatCareState state = CatCareHelper.getState(cat);
			renderPanel(
					graphics,
					client,
					cat,
					title(cat, state),
					new String[]{"Hunger", "Thirst", "Bathroom", "Happiness", "Cleanliness", "Affection"},
					new int[]{state.hunger(), state.thirst(), state.bladder(), state.happiness(), state.cleanliness(), state.affection()},
					new int[]{0xFFE6A144, 0xFF4FA8E0, 0xFFE8C25A, 0xFF66CC66, 0xFF6FCF97, 0xFFFF77AA}
			);
		} else if (target instanceof Wolf dog && dog.isTame()) {
			DogCareState state = DogCare.get(dog);
			renderPanel(
					graphics,
					client,
					dog,
					dog.getDisplayName().getString(),
					new String[]{"Hunger", "Thirst", "Happiness", "Cleanliness", "Affection"},
					new int[]{state.hunger(), state.thirst(), state.happiness(), state.cleanliness(), state.affection()},
					new int[]{0xFFE6A144, 0xFF4FA8E0, 0xFF66CC66, 0xFF6FCF97, 0xFFFF77AA}
			);
		} else if (target instanceof HamsterEntity hamster) {
			renderPanel(
					graphics,
					client,
					hamster,
					hamster.getDisplayName().getString() + " (" + hamster.getVariant().getSerializedName() + ")",
					new String[]{"Hunger", "Happiness", "Enclosure Bond"},
					new int[]{hamster.getHunger(), hamster.getHappiness(), hamster.getEnclosureBond()},
					new int[]{0xFFE6A144, 0xFF66CC66, 0xFFBB88FF}
			);
		}
	}

	private static String title(Cat cat, CatCareState state) {
		String name = cat.getDisplayName().getString();
		if (state.isSick()) {
			return name + " - " + Component.translatable(state.ailment().translationKey()).getString();
		}
		return state.stray() ? name + " (" + Component.translatable("screen.cozyhomestead.stray").getString() + ")" : name;
	}

	private static void renderPanel(
			GuiGraphicsExtractor graphics,
			Minecraft client,
			Entity pet,
			String title,
			String[] labels,
			int[] values,
			int[] colors
	) {
		boolean adopted = PetBonds.adoptedDay(pet) != PetBonds.UNKNOWN_DAY;
		int panelWidth = 148;
		int rowHeight = 14;
		int panelHeight = 20 + labels.length * rowHeight + (adopted ? 18 : 6);
		int x = (graphics.guiWidth() - panelWidth) / 2;
		int y = Math.min(graphics.guiHeight() / 2 + 16, graphics.guiHeight() - panelHeight - 2);

		// Cozy dark wood-tinted backdrop + subtle border
		graphics.fill(x, y, x + panelWidth, y + panelHeight, 0xCC241C16);
		graphics.outline(x, y, panelWidth, panelHeight, 0xFFD6A86E);

		graphics.text(client.font, title, x + 6, y + 5, 0xFFFFE9C6, true);

		int barX = x + 70;
		int barWidth = 70;
		for (int i = 0; i < labels.length; i++) {
			int rowY = y + 20 + i * rowHeight;
			graphics.text(client.font, labels[i], x + 6, rowY, 0xFFEAE0D5, false);
			graphics.fill(barX, rowY + 1, barX + barWidth, rowY + 8, 0xFF3C3128);
			int filled = Math.max(0, Math.min(barWidth, (values[i] * barWidth) / 100));
			graphics.fill(barX, rowY + 1, barX + filled, rowY + 8, colors[i]);
		}
		if (adopted) {
			graphics.text(client.font, Component.translatable("screen.cozyhomestead.pet.together",
							PetBonds.adoptedDay(pet), PetBonds.daysTogether(pet)),
					x + 6, y + 21 + labels.length * rowHeight, 0xFFFFB7C8, false);
		}
	}
}
