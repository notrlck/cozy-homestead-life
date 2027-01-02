package dev.cozyhomestead.datagen;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.HomesteadItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.advancements.triggers.ImpossibleTrigger;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ItemLike;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Generates Cozy Homestead Life's advancement tree under {@code data/cozyhomestead/advancement/}.
 */
public class HomesteadAdvancementProvider extends FabricAdvancementProvider {
	private static final Identifier TAB_BACKGROUND = Identifier.withDefaultNamespace("block/oak_planks");

	public HomesteadAdvancementProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
		super(output, registriesFuture);
	}

	@Override
	public void generateAdvancement(HolderLookup.Provider registries, Consumer<AdvancementHolder> consumer) {
		AdvancementHolder root = Advancement.Builder.advancement()
				.display(
						HomesteadItems.HOMESTEAD_GUIDE,
						Component.translatable("advancement.cozyhomestead.root.title"),
						Component.translatable("advancement.cozyhomestead.root.description"),
						TAB_BACKGROUND,
						AdvancementType.TASK,
						true,
						false,
						false
				)
				.addCriterion("has_guide", InventoryChangeTrigger.TriggerInstance.hasItems(HomesteadItems.HOMESTEAD_GUIDE))
				.addCriterion("triggered", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
				.requirements(net.minecraft.advancements.AdvancementRequirements.Strategy.OR)
				.save(consumer, HomesteadAdvancements.ROOT.toString());

		// Cat Care branch
		AdvancementHolder catSetup = child(
				consumer,
				root,
				HomesteadAdvancements.CAT_FIRST_SETUP,
				HomesteadBlocks.CAT_BOWL,
				"cat_care.first_setup",
				AdvancementType.TASK
		);
		AdvancementHolder catGroomWalk = child(
				consumer,
				catSetup,
				HomesteadAdvancements.CAT_GROOM_AND_WALK,
				HomesteadItems.CAT_BRUSH,
				"cat_care.groom_and_walk",
				AdvancementType.TASK
		);
		child(
				consumer,
				catGroomWalk,
				HomesteadAdvancements.CAT_COZY_BOND,
				HomesteadItems.CAT_HARNESS,
				"cat_care.cozy_bond",
				AdvancementType.GOAL
		);

		child(
				consumer,
				catSetup,
				HomesteadAdvancements.CAT_FIRST_ADOPTION,
				HomesteadBlocks.ADOPTION_COUNTER,
				"cat_care.first_adoption",
				AdvancementType.TASK
		);
		child(
				consumer,
				catSetup,
				HomesteadAdvancements.CAT_FIRST_RESCUE,
				HomesteadItems.WET_CAT_FOOD,
				"cat_care.first_rescue",
				AdvancementType.GOAL
		);
		child(
				consumer,
				catSetup,
				HomesteadAdvancements.DOG_FIRST_FETCH,
				HomesteadItems.FETCH_BALL,
				"cat_care.first_fetch",
				AdvancementType.TASK
		);
		child(
				consumer,
				catSetup,
				HomesteadAdvancements.CAT_FIRST_CURE,
				HomesteadItems.PET_FIRST_AID_KIT,
				"cat_care.first_cure",
				AdvancementType.GOAL
		);

		// Hamsters branch
		AdvancementHolder hamsterTame = child(
				consumer,
				root,
				HomesteadAdvancements.HAMSTER_FIRST_TAME,
				HomesteadItems.HAMSTER_SEED_MIX,
				"hamsters.first_tame",
				AdvancementType.TASK
		);
		AdvancementHolder hamsterPouch = child(
				consumer,
				hamsterTame,
				HomesteadAdvancements.HAMSTER_CARRY_POUCH,
				HomesteadItems.CARRY_POUCH,
				"hamsters.carry_pouch",
				AdvancementType.TASK
		);
		child(
				consumer,
				hamsterPouch,
				HomesteadAdvancements.HAMSTER_CAGE_AND_WHEEL,
				HomesteadBlocks.HAMSTER_CAGE,
				"hamsters.cage_and_wheel",
				AdvancementType.GOAL
		);

		// Homestead Kitchen branch
		AdvancementHolder firstCook = child(
				consumer,
				root,
				HomesteadAdvancements.KITCHEN_FIRST_COOK,
				HomesteadBlocks.COOKING_SKILLET,
				"homestead_kitchen.first_cook",
				AdvancementType.TASK
		);
		AdvancementHolder cozyDish = child(
				consumer,
				firstCook,
				HomesteadAdvancements.KITCHEN_COZY_DISH,
				HomesteadItems.TOMATO_BASIL_SOUP,
				"homestead_kitchen.cozy_dish",
				AdvancementType.GOAL
		);
		child(
				consumer,
				cozyDish,
				HomesteadAdvancements.KITCHEN_ARTISANAL_DISH,
				HomesteadItems.LAVENDER_HERBAL_TEA,
				"homestead_kitchen.artisanal_dish",
				AdvancementType.CHALLENGE
		);

		// Shopkeeping branch
		AdvancementHolder openShop = child(
				consumer,
				root,
				HomesteadAdvancements.SHOP_OPEN_SHOP,
				HomesteadBlocks.SHOP_SIGN,
				"shopkeeping.open_shop",
				AdvancementType.TASK
		);
		AdvancementHolder firstSale = child(
				consumer,
				openShop,
				HomesteadAdvancements.SHOP_FIRST_SALE,
				HomesteadItems.HOMESTEAD_COIN,
				"shopkeeping.first_sale",
				AdvancementType.GOAL
		);
		child(
				consumer,
				firstSale,
				HomesteadAdvancements.SHOP_DUSK_SUMMARY,
				HomesteadItems.SHOP_LEDGER,
				"shopkeeping.dusk_summary",
				AdvancementType.CHALLENGE
		);

		// Home branch
		child(
				consumer,
				root,
				HomesteadAdvancements.HOME_FIRST_FURNITURE,
				HomesteadBlocks.COZY_CHAIR,
				"home.first_furniture",
				AdvancementType.TASK
		);

		// Village branch
		AdvancementHolder firstFriend = child(
				consumer,
				root,
				HomesteadAdvancements.VILLAGE_FIRST_FRIEND,
				HomesteadItems.LAVENDER_COOKIES,
				"village.first_friend",
				AdvancementType.TASK
		);
		child(
				consumer,
				firstFriend,
				HomesteadAdvancements.VILLAGE_CONTEST_WINNER,
				HomesteadBlocks.NOTICE_BOARD,
				"village.contest_winner",
				AdvancementType.GOAL
		);
	}

	private static AdvancementHolder child(
			Consumer<AdvancementHolder> consumer,
			AdvancementHolder parent,
			Identifier id,
			ItemLike icon,
			String langSuffix,
			AdvancementType type
	) {
		return Advancement.Builder.advancement()
				.parent(parent)
				.display(
						icon,
						Component.translatable("advancement.cozyhomestead." + langSuffix + ".title"),
						Component.translatable("advancement.cozyhomestead." + langSuffix + ".description"),
						null,
						type,
						true,
						true,
						false
				)
				.addCriterion("achieved", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
				.save(consumer, id.toString());
	}
}
