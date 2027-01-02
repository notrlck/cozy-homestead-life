package dev.cozyhomestead.client;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.network.BuyOfferPayload;
import dev.cozyhomestead.network.SellItemPayload;
import dev.cozyhomestead.network.TreatCatsPayload;
import dev.cozyhomestead.network.WithdrawCoinsPayload;
import dev.cozyhomestead.pet.cat.CatBreeds;
import dev.cozyhomestead.pet.dog.DogBreeds;
import dev.cozyhomestead.pet.hamster.HamsterVariant;
import dev.cozyhomestead.shop.CoinPurse;
import dev.cozyhomestead.shop.DemandCategory;
import dev.cozyhomestead.shop.MarketDemand;
import dev.cozyhomestead.shop.NpcShop;
import dev.cozyhomestead.shop.NpcShopService;
import dev.cozyhomestead.shop.SellPrice;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Buy/sell screen for villager-run shops. It only displays prices and sends requests; the server decides every trade.
 */
public class NpcShopScreen extends Screen {
	private static final int PANEL_W = 290;
	private static final int PANEL_H = 232;
	private static final int ROWS_PER_PAGE = 7;
	private static final int ROW_HEIGHT = 20;
	private static final int SELL = 1;
	private static final int DOGS = 1;
	private static final int HAMSTERS = 2;
	private static final int SUPPLIES = 3;

	private final NpcShop shop;
	private final @Nullable DemandCategory featured;
	private final List<Row> rows = new ArrayList<>();
	/** 0 buys or adopts cats, {@link #SELL} sells at the store, {@link #DOGS}, {@link #HAMSTERS}, and {@link #SUPPLIES} belong to the pet store. */
	private int tab;
	private int page;
	private int inventoryFingerprint;

	public NpcShopScreen(NpcShop shop, @Nullable DemandCategory featured) {
		super(Component.translatable(shop.titleKey()));
		this.shop = shop;
		this.featured = featured;
	}

	/**
	 * {@code slot} is the inventory slot being sold from, or -1 for a purchase.
	 * {@code perItems} is how many items a sale needs for {@code price} coins.
	 */
	private record Row(ItemStack icon, Component name, int price, int perItems, int index, int slot) {
	}

	@Override
	protected void init() {
		Player player = this.minecraft.player;
		if (player == null) {
			return;
		}
		inventoryFingerprint = fingerprint(player);
		rows.clear();
		if (shop == NpcShop.STORE && tab == SELL) {
			collectSellRows(player);
		} else {
			collectBuyRows(player);
		}
		int pages = pageCount();
		page = Math.min(page, pages - 1);

		int left = left();
		int top = top();
		if (shop == NpcShop.STORE) {
			tab(left + 10, 60, "screen.cozyhomestead.npc_shop.buy", 0);
			tab(left + 74, 60, "screen.cozyhomestead.npc_shop.sell", SELL);
		} else if (shop == NpcShop.ADOPTION) {
			tab(left + 10, 36, "screen.cozyhomestead.npc_shop.cats", 0);
			tab(left + 48, 36, "screen.cozyhomestead.npc_shop.dogs", DOGS);
			tab(left + 86, 60, "screen.cozyhomestead.npc_shop.hamsters", HAMSTERS);
			tab(left + 148, 54, "screen.cozyhomestead.npc_shop.supplies", SUPPLIES);
		} else if (shop == NpcShop.VET) {
			addRenderableWidget(Button.builder(
							Component.translatable("screen.cozyhomestead.npc_shop.treat", NpcShopService.VET_TREATMENT_PRICE),
							btn -> ClientPlayNetworking.send(TreatCatsPayload.INSTANCE))
					.bounds(left + 10, top + 22, PANEL_W - 20, 18)
					.build());
		}

		addWithdrawButtons(player);

		int first = page * ROWS_PER_PAGE;
		for (int i = first; i < Math.min(rows.size(), first + ROWS_PER_PAGE); i++) {
			addRowButtons(rows.get(i), rowY(i - first), player);
		}

		Button previous = addRenderableWidget(Button.builder(Component.literal("<"), btn -> turnPage(-1))
				.bounds(left + 10, top + PANEL_H - 24, 24, 18).build());
		previous.active = page > 0;
		Button next = addRenderableWidget(Button.builder(Component.literal(">"), btn -> turnPage(1))
				.bounds(left + PANEL_W - 34, top + PANEL_H - 24, 24, 18).build());
		next.active = page < pages - 1;
		addRenderableWidget(Button.builder(Component.translatable("gui.done"), btn -> onClose())
				.bounds(left + (PANEL_W - 80) / 2, top + PANEL_H - 24, 80, 18).build());
	}

	private void tab(int x, int width, String key, int index) {
		Button button = addRenderableWidget(Button.builder(Component.translatable(key), btn -> {
			tab = index;
			page = 0;
			rebuildWidgets();
		}).bounds(x, top() + 22, width, 18).build());
		button.active = tab != index;
	}

	private void addWithdrawButtons(Player player) {
		int x = left() + PANEL_W - 10 - WithdrawCoinsPayload.AMOUNTS.size() * 28 + 2;
		for (int amount : WithdrawCoinsPayload.AMOUNTS) {
			Button button = addRenderableWidget(Button.builder(Component.literal(Integer.toString(amount)),
							btn -> ClientPlayNetworking.send(new WithdrawCoinsPayload(amount)))
					.bounds(x, withdrawY(), 26, 18).build());
			button.active = CoinPurse.wallet(player) >= amount;
			x += 28;
		}
	}

	/** Beside the tabs. The Pet Store has too many tabs for that, and the vet a wide button but few goods. */
	private int withdrawY() {
		return switch (shop) {
			case STORE -> top() + 22;
			case ADOPTION -> rowY(ROWS_PER_PAGE);
			case VET -> rowY(ROWS_PER_PAGE - 1);
		};
	}

	private void addRowButtons(Row row, int y, Player player) {
		int right = left() + PANEL_W - 10;
		if (row.slot() >= 0) {
			Button one = addRenderableWidget(Button.builder(Component.translatable("screen.cozyhomestead.npc_shop.sell_some", row.perItems()), btn -> sell(row, false))
					.bounds(right - 78, y, 38, 18).build());
			Button all = addRenderableWidget(Button.builder(Component.translatable("screen.cozyhomestead.npc_shop.sell_all"), btn -> sell(row, true))
					.bounds(right - 38, y, 38, 18).build());
			one.active = row.icon().getCount() >= row.perItems();
			all.active = one.active;
			return;
		}
		Button buy = addRenderableWidget(Button.builder(
						Component.translatable(shop == NpcShop.ADOPTION && tab != SUPPLIES
								? "screen.cozyhomestead.npc_shop.adopt"
								: "screen.cozyhomestead.npc_shop.buy"),
						btn -> ClientPlayNetworking.send(new BuyOfferPayload(shop.ordinal(), row.index())))
				.bounds(right - 50, y, 50, 18).build());
		buy.active = CoinPurse.canAfford(player, row.price());
	}

	private static void sell(Row row, boolean wholeStack) {
		ClientPlayNetworking.send(new SellItemPayload(row.slot(), row.icon().getItem(), wholeStack));
	}

	private void collectBuyRows(Player player) {
		if (shop == NpcShop.ADOPTION && tab == 0) {
			var collected = player.getAttachedOrCreate(HomesteadAttachments.CAT_BREEDS);
			for (int i = 0; i < CatBreeds.ALL.size(); i++) {
				CatBreeds.Breed breed = CatBreeds.ALL.get(i);
				MutableComponent name = Component.translatable(breed.translationKey());
				if (!collected.contains(breed.id())) {
					name = Component.translatable("screen.cozyhomestead.npc_shop.new_breed", name);
				}
				rows.add(new Row(new ItemStack(Items.CAT_SPAWN_EGG), name, breed.price(), 1, i, -1));
			}
			return;
		}
		if (shop == NpcShop.ADOPTION && tab == DOGS) {
			for (int i = 0; i < DogBreeds.ALL.size(); i++) {
				rows.add(new Row(new ItemStack(Items.WOLF_SPAWN_EGG), Component.translatable(DogBreeds.translationKey(DogBreeds.ALL.get(i))),
						DogBreeds.PRICE, 1, CatBreeds.ALL.size() + i, -1));
			}
			return;
		}
		if (shop == NpcShop.ADOPTION && tab == HAMSTERS) {
			for (HamsterVariant coat : HamsterVariant.values()) {
				rows.add(new Row(new ItemStack(HomesteadItems.HAMSTER_SPAWN_EGG), Component.translatable(coat.translationKey()),
						HamsterVariant.ADOPTION_PRICE, 1, CatBreeds.ALL.size() + DogBreeds.ALL.size() + coat.ordinal(), -1));
			}
			return;
		}
		List<NpcShop.Offer> offers = shop.offers();
		int firstIndex = shop == NpcShop.ADOPTION ? NpcShopService.petCount() : 0;
		for (int i = 0; i < offers.size(); i++) {
			NpcShop.Offer offer = offers.get(i);
			ItemStack icon = new ItemStack(offer.item(), offer.count());
			rows.add(new Row(icon, icon.getHoverName(), offer.price(), 1, firstIndex + i, -1));
		}
	}

	private void collectSellRows(Player player) {
		NonNullList<ItemStack> items = player.getInventory().getNonEquipmentItems();
		for (int slot = 0; slot < items.size(); slot++) {
			ItemStack stack = items.get(slot);
			SellPrice price = SellPrice.of(stack);
			if (price != null) {
				rows.add(new Row(stack.copy(), stack.getHoverName(),
						MarketDemand.withBonus(price.coins(), stack, featured), price.items(), -1, slot));
			}
		}
	}

	@Override
	public void tick() {
		super.tick();
		// Coins, stock, and newly collected breeds all change outside this screen
		if (this.minecraft.player != null && fingerprint(this.minecraft.player) != inventoryFingerprint) {
			rebuildWidgets();
		}
	}

	private static int fingerprint(Player player) {
		int hash = player.getAttachedOrCreate(HomesteadAttachments.CAT_BREEDS).size() * 31 + CoinPurse.wallet(player);
		for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
			hash = hash * 31 + ItemStack.hashItemAndComponents(stack) * 31 + stack.getCount();
		}
		return hash;
	}

	private void turnPage(int delta) {
		page += delta;
		rebuildWidgets();
	}

	private int pageCount() {
		return Math.max(1, (rows.size() + ROWS_PER_PAGE - 1) / ROWS_PER_PAGE);
	}

	private int left() {
		return (this.width - PANEL_W) / 2;
	}

	private int top() {
		return (this.height - PANEL_H) / 2;
	}

	private int rowY(int visibleIndex) {
		return top() + 46 + visibleIndex * ROW_HEIGHT;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		int left = left();
		int top = top();
		graphics.fill(left, top, left + PANEL_W, top + PANEL_H, 0xF02B2017);
		graphics.outline(left, top, PANEL_W, PANEL_H, 0xFFE2B778);
		graphics.text(this.font, this.title, left + 10, top + 8, 0xFFFFE9C6, true);
		if (this.minecraft.player != null) {
			Component coins = Component.translatable("screen.cozyhomestead.npc_shop.coins",
					CoinPurse.wallet(this.minecraft.player), CoinPurse.inventoryCoins(this.minecraft.player));
			graphics.text(this.font, coins, left + PANEL_W - 10 - this.font.width(coins), top + 8, 0xFFFFD866, false);
		}

		Component withdraw = Component.translatable("screen.cozyhomestead.npc_shop.withdraw");
		int withdrawRight = left + PANEL_W - 14 - WithdrawCoinsPayload.AMOUNTS.size() * 28;
		graphics.text(this.font, withdraw, withdrawRight - this.font.width(withdraw), withdrawY() + 5, 0xFFD9C7B2, false);
		if (shop == NpcShop.STORE && featured != null) {
			graphics.text(this.font, Component.translatable("screen.cozyhomestead.demand.today",
					Component.translatable(featured.translationKey())), left + 12, rowY(ROWS_PER_PAGE) + 2, 0xFF9AD98A, false);
		}

		if (rows.isEmpty()) {
			graphics.textWithWordWrap(this.font, Component.translatable("screen.cozyhomestead.npc_shop.nothing_to_sell"),
					left + 14, rowY(0) + 5, PANEL_W - 28, 0xFFEFE4D6, false);
		}
		int first = page * ROWS_PER_PAGE;
		for (int i = first; i < Math.min(rows.size(), first + ROWS_PER_PAGE); i++) {
			Row row = rows.get(i);
			int y = rowY(i - first);
			graphics.item(row.icon(), left + 12, y + 1);
			graphics.itemDecorations(this.font, row.icon(), left + 12, y + 1);
			graphics.text(this.font, row.name(), left + 34, y + 5, 0xFFEFE4D6, false);
			Component price = Component.translatable("screen.cozyhomestead.npc_shop.price", row.price());
			int priceRight = left + PANEL_W - (row.slot() >= 0 ? 94 : 66);
			graphics.text(this.font, price, priceRight - this.font.width(price), y + 5, 0xFFFFD866, false);
		}
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}
}
