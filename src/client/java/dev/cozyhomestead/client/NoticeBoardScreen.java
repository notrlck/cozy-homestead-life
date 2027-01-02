package dev.cozyhomestead.client;

import dev.cozyhomestead.network.JoinContestPayload;
import dev.cozyhomestead.network.OpenNoticeBoardPayload;
import dev.cozyhomestead.season.Season;
import dev.cozyhomestead.shop.DemandCategory;
import dev.cozyhomestead.village.Friendship;
import dev.cozyhomestead.village.VillageContests;
import dev.cozyhomestead.village.VillageEvent;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;

/** The village Notice Board: season, event calendar, demand, and friends. */
public class NoticeBoardScreen extends Screen {
	private static final int PANEL_W = 320;
	private static final int PANEL_H = 200;
	private static final int COLUMN_2 = 172;
	private static final int ROW = 13;

	private final OpenNoticeBoardPayload data;

	public NoticeBoardScreen(OpenNoticeBoardPayload data) {
		super(Component.translatable("screen.cozyhomestead.notice_board.title"));
		this.data = data;
	}

	@Override
	protected void init() {
		int left = (this.width - PANEL_W) / 2;
		int buttonY = (this.height - PANEL_H) / 2 + PANEL_H - 26;
		boolean canJoin = VillageContests.Status.byOrdinal(data.contestStatus()) == VillageContests.Status.CAN_JOIN;
		if (canJoin) {
			VillageEvent event = VillageEvent.byOrdinal(data.events().getFirst());
			addRenderableWidget(Button.builder(
							Component.translatable(event == VillageEvent.CAT_SHOW
									? "screen.cozyhomestead.notice_board.enter_cat"
									: "screen.cozyhomestead.notice_board.join_fishing"),
							btn -> ClientPlayNetworking.send(new JoinContestPayload(data.pos())))
					.bounds(left + 12, buttonY, 150, 20)
					.build());
		}
		addRenderableWidget(Button.builder(Component.translatable("gui.done"), btn -> onClose())
				.bounds(canJoin ? left + PANEL_W - 92 : left + (PANEL_W - 80) / 2, buttonY, 80, 20)
				.build());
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

		Season season = data.season() < 0 ? null : Season.values()[data.season() % Season.values().length];
		Component date = season == null
				? Component.translatable("screen.cozyhomestead.notice_board.day", data.day())
				: Component.translatable("screen.cozyhomestead.notice_board.season_day",
						Component.translatable(season.translationKey()), data.dayOfSeason(), data.day());
		graphics.text(this.font, date, left + PANEL_W - 12 - this.font.width(date), top + 9, 0xFFF2C84B, false);

		int x = left + 12;
		int y = top + 28;
		heading(graphics, "screen.cozyhomestead.notice_board.events", x, y);
		List<Integer> events = data.events();
		for (int i = 0; i < events.size(); i++) {
			VillageEvent event = VillageEvent.byOrdinal(events.get(i));
			MutableComponent when = i == 0
					? Component.translatable("screen.cozyhomestead.notice_board.today")
					: Component.translatable("screen.cozyhomestead.notice_board.day", data.day() + i);
			graphics.text(this.font, when, x, y + ROW * (i + 1), i == 0 ? 0xFFFFE9C6 : 0xFFB9A792, false);
			graphics.text(this.font,
					Component.translatable(event == null ? "screen.cozyhomestead.notice_board.quiet" : event.translationKey()),
					x + 52, y + ROW * (i + 1), event == null ? 0xFF8A7A6A : 0xFF9AD98A, false);
		}
		Component contest = contestLine();
		if (contest != null) {
			graphics.textWithWordWrap(this.font, contest, x, y + ROW * 8 + 4, 148, 0xFFF2C84B, false);
		}

		x = left + COLUMN_2;
		heading(graphics, "screen.cozyhomestead.notice_board.market", x, y);
		drawDemand(graphics, "screen.cozyhomestead.notice_board.today", data.demandToday(), x, y + ROW);
		drawDemand(graphics, "screen.cozyhomestead.notice_board.tomorrow", data.demandTomorrow(), x, y + 2 * ROW);
		if (season != null) {
			graphics.text(this.font, Component.translatable("screen.cozyhomestead.notice_board.in_season",
					Component.translatable(season.favorite().translationKey())), x, y + 3 * ROW, 0xFF9AD98A, false);
		}

		heading(graphics, "screen.cozyhomestead.notice_board.friends", x, y + 4 * ROW + 6);
		if (data.friends().isEmpty()) {
			graphics.textWithWordWrap(this.font, Component.translatable("screen.cozyhomestead.notice_board.no_friends"),
					x, y + 5 * ROW + 6, PANEL_W - COLUMN_2 - 12, 0xFF8A7A6A, false);
		}
		for (int i = 0; i < data.friends().size(); i++) {
			OpenNoticeBoardPayload.Friend friend = data.friends().get(i);
			int rowY = y + (5 + i) * ROW + 6;
			graphics.text(this.font, friend.name(), x, rowY, 0xFFEFE4D6, false);
			graphics.text(this.font, Component.translatable(Friendship.Level.of(friend.points()).translationKey()),
					x + 62, rowY, 0xFFFFB7C8, false);
		}
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}

	private Component contestLine() {
		return switch (VillageContests.Status.byOrdinal(data.contestStatus())) {
			case NO_CONTEST, CAN_JOIN -> null;
			case JOINED -> Component.translatable("screen.cozyhomestead.notice_board.fish_caught", data.fishCaught());
			case FINISHED -> Component.translatable("screen.cozyhomestead.notice_board.contest_over");
		};
	}

	private void heading(GuiGraphicsExtractor graphics, String key, int x, int y) {
		graphics.text(this.font, Component.translatable(key), x, y, 0xFFF5CF6B, true);
	}

	private void drawDemand(GuiGraphicsExtractor graphics, String whenKey, int demand, int x, int y) {
		DemandCategory category = DemandCategory.byOrdinal(demand);
		if (category != null) {
			graphics.text(this.font, Component.translatable(whenKey), x, y, 0xFFB9A792, false);
			graphics.text(this.font, Component.translatable(category.translationKey()), x + 54, y, 0xFFEFE4D6, false);
		}
	}
}
