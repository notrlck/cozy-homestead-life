package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.HomesteadAdvancements;
import dev.cozyhomestead.HomesteadBlockEntities;
import dev.cozyhomestead.HomesteadItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class CatBowlBlock extends Block implements EntityBlock {
	public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 0, 4);
	public static final EnumProperty<FoodType> FOOD_TYPE = EnumProperty.create("food_type", FoodType.class);
	private static final VoxelShape SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 3.0, 12.0);

	public CatBowlBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(SERVINGS, 0)
				.setValue(FOOD_TYPE, FoodType.EMPTY));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(SERVINGS, FOOD_TYPE);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new CatBowlBlockEntity(pos, state);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		if (placer instanceof ServerPlayer serverPlayer) {
			HomesteadAdvancements.grant(serverPlayer, HomesteadAdvancements.CAT_FIRST_SETUP);
		}
	}

	@Override
	protected InteractionResult useItemOn(
			ItemStack stack,
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			BlockHitResult hitResult
	) {
		if (!(level.getBlockEntity(pos) instanceof CatBowlBlockEntity bowl)) {
			return InteractionResult.PASS;
		}

		FoodType offered = foodTypeForStack(stack);
		if (offered == FoodType.EMPTY) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}

		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		if (!bowl.tryFill(offered)) {
			player.sendOverlayMessage(Component.translatable("message.cozyhomestead.cat_bowl.full"));
			return InteractionResult.CONSUME;
		}

		if (stack.is(Items.WATER_BUCKET)) {
			bowl.tryFill(offered);
		}

		if (!player.getAbilities().instabuild) {
			if (stack.is(Items.MILK_BUCKET) || stack.is(Items.WATER_BUCKET)) {
				player.setItemInHand(hand, new ItemStack(Items.BUCKET));
			} else if (stack.is(Items.POTION)) {
				player.setItemInHand(hand, new ItemStack(Items.GLASS_BOTTLE));
			} else {
				stack.shrink(1);
			}
		}

		level.playSound(null, pos, SoundEvents.GENERIC_EAT.value(), SoundSource.BLOCKS, 0.6f, 1.2f);
		player.sendOverlayMessage(Component.translatable(
				"message.cozyhomestead.cat_bowl.filled",
				Component.translatable("food_type.cozyhomestead." + offered.getSerializedName()),
				bowl.getServings()
		));
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof CatBowlBlockEntity bowl) {
			if (bowl.isEmpty()) {
				player.sendOverlayMessage(Component.translatable("message.cozyhomestead.cat_bowl.empty"));
			} else {
				player.sendOverlayMessage(Component.translatable(
						"message.cozyhomestead.cat_bowl.status",
						Component.translatable("food_type.cozyhomestead." + bowl.getFoodType().getSerializedName()),
						bowl.getServings()
				));
			}
		}
		return InteractionResult.SUCCESS;
	}

	private static FoodType foodTypeForStack(ItemStack stack) {
		if (stack.is(HomesteadItems.DRY_KIBBLE)) {
			return FoodType.DRY_KIBBLE;
		}
		if (stack.is(HomesteadItems.WET_CAT_FOOD)
				|| stack.is(HomesteadItems.ARTISAN_PET_TREATS)
				|| CatCareHelper.isFreshCookedFish(stack)) {
			return FoodType.WET_FOOD;
		}
		if (stack.is(Items.MILK_BUCKET)) {
			return FoodType.MILK;
		}
		if (stack.is(Items.WATER_BUCKET) || isWaterBottle(stack)) {
			return FoodType.WATER;
		}
		return FoodType.EMPTY;
	}

	private static boolean isWaterBottle(ItemStack stack) {
		return stack.is(Items.POTION)
				&& stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER);
	}

	public enum FoodType implements StringRepresentable {
		EMPTY("empty", 0, 0, 0, 0),
		DRY_KIBBLE("dry_kibble", 28, 8, 2, 0),
		WET_FOOD("wet_food", 42, 16, 5, 10),
		MILK("milk", 20, 14, 4, 30),
		WATER("water", 0, 0, 0, 50);

		private final String name;
		private final int hungerGain;
		private final int happinessGain;
		private final int affectionGain;
		private final int thirstGain;

		FoodType(String name, int hungerGain, int happinessGain, int affectionGain, int thirstGain) {
			this.name = name;
			this.hungerGain = hungerGain;
			this.happinessGain = happinessGain;
			this.affectionGain = affectionGain;
			this.thirstGain = thirstGain;
		}

		public int hungerGain() {
			return hungerGain;
		}

		public int happinessGain() {
			return happinessGain;
		}

		public int affectionGain() {
			return affectionGain;
		}

		public int thirstGain() {
			return thirstGain;
		}

		@Override
		public String getSerializedName() {
			return name;
		}

		public static FoodType byName(String name) {
			for (FoodType type : values()) {
				if (type.name.equals(name)) {
					return type;
				}
			}
			return EMPTY;
		}
	}
}
