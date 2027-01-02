package dev.cozyhomestead.client;

import dev.cozyhomestead.network.OpenVillagerFriendPayload;
import dev.cozyhomestead.network.VillagerFriendActionPayload;
import dev.cozyhomestead.village.Friendship;
import dev.cozyhomestead.village.VillagerFriends;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** A villager's friendship, favorite thing, and request of the day. */
public class VillagerFriendScreen extends Screen {
	private static final Identifier HEART = Identifier.withDefaultNamespace("hud/heart/full");
	private static final Identifier HALF_HEART = Identifier.withDefaultNamespace("hud/heart/half");
	private static final Identifier EMPTY_HEART = Identifier.withDefaultNamespace("hud/heart/container");
	private static final int PANEL_W = 236;
	private static final int PANEL_H = 156;
	private static final int HEARTS = 10;

	private final OpenVillagerFriendPayload data;

	public VillagerFriendScreen(OpenVillagerFriendPayload data) {
		super(Component.literal(data.name()));
		this.data = data;
	}

	@Override
	protected void init() {
		int left = (this.width - PANEL_W) / 2;
		int top = (this.height - PANEL_H) / 2;
		ItemStack held = this.minecraft.player == null ? ItemStack.EMPTY : this.minecraft.player.getMainHandItem();
		if (!data.giftedToday()) {
			Button gift = addRenderableWidget(Button.builder(
							Component.translatable("screen.cozyhomestead.friend.give"),
							btn -> act(VillagerFriends.ACTION_GIFT))
					.bounds(left + PANEL_W - 82, top + 72, 70, 18)
					.build());
			gift.active = !held.isEmpty();
		}
		if (!data.request().isEmpty() && !data.helpedToday()) {
			Button deliver = addRenderableWidget(Button.builder(
							Component.translatable("screen.cozyhomestead.friend.deliver"),
							btn -> act(VillagerFriends.ACTION_REQUEST))
					.bounds(left + PANEL_W - 82, top + 102, 70, 18)
					.build());
			deliver.active = carriedForRequest() >= data.request().getCount();
		}
		addRenderableWidget(Button.builder(Component.translatable("gui.done"), btn -> onClose())
				.bounds(left + (PANEL_W - 80) / 2, top + PANEL_H - 24, 80, 18)
				.build());
	}

	private int carriedForRequest() {
		return this.minecraft.player == null ? 0 : this.minecraft.player.getInventory().countItem(data.request().getItem());
	}

	private void act(int action) {
		ClientPlayNetworking.send(new VillagerFriendActionPayload(data.entityId(), action));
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
		graphics.fill(left, top, left + PANEL_W, top + PANEL_H, 0xEE2B211A);
		graphics.outline(left, top, PANEL_W, PANEL_H, 0xFFE2B778);
		graphics.text(this.font, this.title, x, top + 9, 0xFFFFE9C6, true);
		Component level = Component.translatable(Friendship.Level.of(data.points()).translationKey());
		graphics.text(this.font, level, left + PANEL_W - 12 - this.font.width(level), top + 9, 0xFFFFB7C8, false);

		int halfHearts = data.points() * HEARTS * 2 / Friendship.MAX;
		for (int i = 0; i < HEARTS; i++) {
			int heartX = x + i * 10;
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, EMPTY_HEART, heartX, top + 24, 9, 9);
			if (halfHearts > i * 2) {
				graphics.blitSprite(RenderPipelines.GUI_TEXTURED, halfHearts == i * 2 + 1 ? HALF_HEART : HEART, heartX, top + 24, 9, 9);
			}
		}

		graphics.text(this.font, Component.translatable("screen.cozyhomestead.friend.favorite"), x, top + 46, 0xFFB9A792, false);
		if (data.favorite().isEmpty()) {
			graphics.text(this.font, Component.translatable("screen.cozyhomestead.friend.favorite_unknown"), x + 52, top + 46, 0xFF8A7A6A, false);
		} else {
			graphics.fakeItem(data.favorite(), x + 50, top + 41);
			graphics.text(this.font, data.favorite().getHoverName(), x + 70, top + 46, 0xFFEFE4D6, false);
		}

		ItemStack held = this.minecraft.player == null ? ItemStack.EMPTY : this.minecraft.player.getMainHandItem();
		graphics.text(this.font, Component.translatable("screen.cozyhomestead.friend.gift"), x, top + 77, 0xFFB9A792, false);
		if (data.giftedToday()) {
			graphics.text(this.font, Component.translatable("screen.cozyhomestead.friend.gifted"), x + 52, top + 77, 0xFF9AD98A, false);
		} else if (held.isEmpty()) {
			graphics.text(this.font, Component.translatable("screen.cozyhomestead.friend.hold_item"), x + 52, top + 77, 0xFF8A7A6A, false);
		} else {
			graphics.fakeItem(held, x + 50, top + 72);
		}

		graphics.text(this.font, Component.translatable("screen.cozyhomestead.friend.request"), x, top + 107, 0xFFB9A792, false);
		if (data.request().isEmpty() || data.helpedToday()) {
			graphics.text(this.font, Component.translatable(data.helpedToday()
							? "screen.cozyhomestead.friend.helped" : "screen.cozyhomestead.friend.no_request"),
					x + 52, top + 107, data.helpedToday() ? 0xFF9AD98A : 0xFF8A7A6A, false);
		} else {
			graphics.fakeItem(data.request(), x + 50, top + 102);
			graphics.text(this.font, carriedForRequest() + "/" + data.request().getCount(), x + 70, top + 102, 0xFFEFE4D6, false);
			graphics.text(this.font, Component.translatable("screen.cozyhomestead.friend.reward", data.reward()),
					x + 70, top + 112, 0xFFFFD866, false);
		}
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}
}
