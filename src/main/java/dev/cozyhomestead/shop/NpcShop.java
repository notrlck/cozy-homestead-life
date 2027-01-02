package dev.cozyhomestead.shop;

import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.HomesteadConstants;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.cooking.CozyMealItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The three villager-run shops. Each belongs to one villager profession whose job site is the matching counter block.
 */
public enum NpcShop {
	STORE("shopkeeper"),
	ADOPTION("cat_breeder"),
	VET("veterinarian");

	private final ResourceKey<VillagerProfession> profession;

	NpcShop(String professionPath) {
		this.profession = ResourceKey.create(Registries.VILLAGER_PROFESSION, HomesteadConstants.id(professionPath));
	}

	public ResourceKey<VillagerProfession> profession() {
		return profession;
	}

	public String titleKey() {
		return "entity.cozyhomestead.villager." + profession.identifier().getPath();
	}

	public boolean isRunBy(Villager villager) {
		return !villager.isBaby() && villager.isAlive() && villager.getVillagerData().profession().is(profession);
	}

	public static @Nullable NpcShop of(Villager villager) {
		for (NpcShop shop : values()) {
			if (shop.isRunBy(villager)) {
				return shop;
			}
		}
		return null;
	}

	public static @Nullable NpcShop byOrdinal(int ordinal) {
		return ordinal >= 0 && ordinal < values().length ? values()[ordinal] : null;
	}

	/** Items for sale. In the pet store's index order cats and dogs come first, see {@code CatBreeds.ALL} and {@code DogBreeds.ALL}. */
	public List<Offer> offers() {
		return switch (this) {
			case STORE -> StoreOffers.LIST;
			case ADOPTION -> PetStoreOffers.LIST;
			case VET -> VetOffers.LIST;
		};
	}

	public record Offer(ItemLike item, int count, int price, boolean furniture) {
		private static Offer furniture(ItemLike item, int price) {
			return new Offer(item, 1, price, true);
		}

		/** Ready-made food costs more than a stall can earn from it, so cooking stays worthwhile. */
		private static Offer meal(CozyMealItem meal) {
			return new Offer(meal, 1, CozyMealItem.effectiveSellValue(new ItemStack(meal)) * 2, false);
		}

		private static Offer supply(ItemLike item, int count, int price) {
			return new Offer(item, count, price, false);
		}
	}

	// Holders keep the offer lists from touching items before registration
	private static final class StoreOffers {
		private static final List<Offer> LIST = List.of(
				Offer.furniture(HomesteadBlocks.COZY_CHAIR, 12),
				Offer.furniture(HomesteadBlocks.DINING_TABLE, 16),
				Offer.furniture(HomesteadBlocks.COZY_SOFA, 24),
				Offer.furniture(HomesteadBlocks.COZY_RUG, 8),
				Offer.furniture(HomesteadBlocks.COZY_LAMP, 14),
				Offer.furniture(Items.BOOKSHELF, 14),
				Offer.furniture(HomesteadBlocks.KITCHEN_SINK, 24),
				Offer.furniture(HomesteadBlocks.COZY_STOVE, 28),
				Offer.furniture(HomesteadBlocks.BATHTUB, 32),
				Offer.furniture(HomesteadBlocks.TOILET, 24),
				Offer.furniture(HomesteadBlocks.COZY_BOOKSHELF, 16),
				Offer.furniture(HomesteadBlocks.POTTED_PLANT, 8),
				Offer.furniture(HomesteadBlocks.WINDOW_CURTAINS, 10),
				Offer.furniture(HomesteadBlocks.WALL_CLOCK, 12),
				Offer.furniture(HomesteadBlocks.DOORMAT, 6),
				Offer.furniture(HomesteadBlocks.PHOTO_FRAME, 10),
				Offer.furniture(HomesteadBlocks.SEASONAL_WREATH, 8),
				Offer.furniture(HomesteadBlocks.NOTICE_BOARD, 16),
				Offer.supply(HomesteadItems.DRY_KIBBLE, 2, 12),
				Offer.supply(HomesteadItems.WET_CAT_FOOD, 2, 12),
				Offer.supply(HomesteadItems.CLEAN_LITTER, 4, 4),
				Offer.supply(HomesteadBlocks.CAT_BOWL, 1, 8),
				Offer.supply(HomesteadBlocks.LITTER_BOX, 1, 12),
				Offer.supply(HomesteadBlocks.CAT_SCRATCHING_POST, 1, 14),
				Offer.supply(HomesteadBlocks.CAT_BED, 1, 14),
				Offer.supply(HomesteadBlocks.CAT_WATER_FOUNTAIN, 1, 20),
				Offer.supply(HomesteadBlocks.COOKING_SKILLET, 1, 14),
				Offer.supply(HomesteadItems.TOMATO_SEEDS, 4, 6),
				Offer.supply(HomesteadItems.STRAWBERRY_SEEDS, 4, 6),
				Offer.supply(HomesteadItems.HERB_SEEDS, 4, 6),
				Offer.supply(HomesteadItems.TOMATO, 1, 3),
				Offer.supply(HomesteadItems.STRAWBERRY, 1, 3),
				Offer.supply(HomesteadItems.CULINARY_HERBS, 1, 3),
				Offer.supply(HomesteadItems.DRIED_LAVENDER, 1, 4),
				Offer.supply(HomesteadBlocks.LAVENDER, 1, 4),
				Offer.supply(HomesteadBlocks.COZY_SUNFLOWER, 1, 4),
				Offer.meal(HomesteadItems.TOMATO_BASIL_SOUP),
				Offer.meal(HomesteadItems.HOMESTEAD_STEW),
				Offer.meal(HomesteadItems.STRAWBERRY_PASTRY),
				Offer.meal(HomesteadItems.LAVENDER_HERBAL_TEA),
				Offer.meal(HomesteadItems.HERB_BASTED_FISH),
				Offer.meal(HomesteadItems.WOODLAND_HUNTERS_STEW),
				Offer.meal(HomesteadItems.LAVENDER_GLAZED_POULTRY),
				Offer.meal(HomesteadItems.CAMPFIRE_HERB_ROAST),
				Offer.meal(HomesteadItems.FLUFFY_PANCAKES),
				Offer.meal(HomesteadItems.GARDEN_OMELETTE),
				Offer.meal(HomesteadItems.BERRY_OATMEAL),
				Offer.meal(HomesteadItems.HERB_BREAD),
				Offer.meal(HomesteadItems.LAVENDER_COOKIES),
				Offer.meal(HomesteadItems.STRAWBERRY_PIE),
				Offer.meal(HomesteadItems.ARTISAN_PET_TREATS),
				Offer.supply(HomesteadBlocks.MARKET_STALL, 1, 30),
				Offer.supply(HomesteadBlocks.TIP_REGISTER, 1, 20),
				Offer.supply(HomesteadBlocks.SHOP_SIGN, 1, 8),
				Offer.supply(HomesteadItems.SHOP_LEDGER, 1, 10),
				Offer.supply(HomesteadItems.HOMESTEAD_GUIDE, 1, 4),
				Offer.supply(HomesteadBlocks.STORE_COUNTER, 1, 40),
				Offer.supply(HomesteadBlocks.ADOPTION_COUNTER, 1, 40),
				Offer.supply(HomesteadBlocks.VET_COUNTER, 1, 40)
		);
	}

	private static final class PetStoreOffers {
		private static final List<Offer> LIST = List.of(
				Offer.supply(HomesteadItems.FEATHER_WAND, 1, 8),
				Offer.supply(HomesteadBlocks.YARN_BALL, 1, 6),
				Offer.supply(HomesteadBlocks.CATNIP_MOUSE, 1, 8),
				Offer.supply(HomesteadItems.CAT_BRUSH, 1, 8),
				Offer.supply(HomesteadItems.CAT_HARNESS, 1, 12),
				Offer.supply(HomesteadItems.DRY_KIBBLE, 2, 12),
				Offer.supply(HomesteadItems.WET_CAT_FOOD, 2, 12),
				Offer.supply(HomesteadBlocks.CAT_BOWL, 1, 8),
				Offer.supply(HomesteadBlocks.CAT_BED, 1, 14),
				Offer.supply(HomesteadBlocks.CAT_SCRATCHING_POST, 1, 14),
				Offer.supply(HomesteadBlocks.CAT_WATER_FOUNTAIN, 1, 20),
				Offer.supply(HomesteadBlocks.LITTER_BOX, 1, 12),
				Offer.supply(HomesteadItems.CLEAN_LITTER, 4, 4),
				Offer.supply(HomesteadItems.LITTER_SCOOP, 1, 8),
				Offer.supply(HomesteadItems.PET_JOURNAL, 1, 10),
				Offer.supply(HomesteadItems.HAMSTER_SPAWN_EGG, 1, 30),
				Offer.supply(HomesteadBlocks.HAMSTER_CAGE, 1, 24),
				Offer.supply(HomesteadBlocks.HAMSTER_WHEEL, 1, 18),
				Offer.supply(HomesteadItems.HAMSTER_BEDDING, 4, 6),
				Offer.supply(HomesteadItems.HAMSTER_SEED_MIX, 2, 12),
				Offer.supply(HomesteadItems.VEGGIE_TREATS, 2, 12),
				Offer.supply(HomesteadItems.CARRY_POUCH, 1, 12),
				Offer.supply(HomesteadItems.CAT_COLLAR, 1, 10),
				Offer.supply(HomesteadBlocks.HAMSTER_TUNNEL, 4, 8),
				Offer.supply(HomesteadItems.FETCH_BALL, 1, 6)
		);
	}

	private static final class VetOffers {
		private static final List<Offer> LIST = List.of(
				Offer.supply(HomesteadItems.CAT_COLD_DROPS, 1, 8),
				Offer.supply(HomesteadItems.CAT_TUMMY_TONIC, 1, 8),
				Offer.supply(HomesteadItems.CAT_VITAMIN_PASTE, 1, 8),
				Offer.supply(HomesteadItems.PET_FIRST_AID_KIT, 1, 16)
		);
	}
}
