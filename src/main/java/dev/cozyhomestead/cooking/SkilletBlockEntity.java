package dev.cozyhomestead.cooking;

import dev.cozyhomestead.HomesteadBlockEntities;
import dev.cozyhomestead.HomesteadBlocks;
import dev.cozyhomestead.HomesteadComponents;
import dev.cozyhomestead.HomesteadItems;
import dev.cozyhomestead.HomesteadRecipes;
import dev.cozyhomestead.HomesteadTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SkilletBlockEntity extends BlockEntity {
	public static final int INGREDIENT_SLOTS = 3;
	private static final int OUTPUT_SLOT = 3;
	private static final int TOTAL_SLOTS = 4;

	private final NonNullList<ItemStack> items = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);
	private int cookProgress = 0;
	private int cookTotalTime = 120;

	public SkilletBlockEntity(BlockPos pos, BlockState state) {
		this(HomesteadBlockEntities.SKILLET, pos, state);
	}

	protected SkilletBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	protected boolean isOven() {
		return false;
	}

	/** Runs while the block entity still exists; the block's own removal hook is too late for its contents. */
	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (level != null) {
			for (ItemStack stack : drainAllItems()) {
				Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
			}
		}
	}

	public boolean hasFinishedDish() {
		return !items.get(OUTPUT_SLOT).isEmpty();
	}

	public ItemStack takeOutput() {
		ItemStack out = items.get(OUTPUT_SLOT);
		items.set(OUTPUT_SLOT, ItemStack.EMPTY);
		syncVisualState(false, false);
		syncToClient();
		return out;
	}

	public boolean tryAddIngredient(ItemStack source) {
		if (source.isEmpty() || hasFinishedDish()) {
			return false;
		}
		for (int i = 0; i < INGREDIENT_SLOTS; i++) {
			if (items.get(i).isEmpty()) {
				items.set(i, source.copyWithCount(1));
				cookProgress = 0;
				syncToClient();
				return true;
			}
		}
		return false;
	}

	public ItemStack popLastIngredient() {
		for (int i = INGREDIENT_SLOTS - 1; i >= 0; i--) {
			if (!items.get(i).isEmpty()) {
				ItemStack removed = items.get(i);
				items.set(i, ItemStack.EMPTY);
				cookProgress = 0;
				syncVisualState(false, false);
				syncToClient();
				return removed;
			}
		}
		return ItemStack.EMPTY;
	}

	public List<ItemStack> getRenderIngredients() {
		List<ItemStack> result = new ArrayList<>(INGREDIENT_SLOTS);
		for (int i = 0; i < INGREDIENT_SLOTS; i++) {
			ItemStack stack = items.get(i);
			if (!stack.isEmpty()) {
				result.add(stack);
			}
		}
		return result;
	}

	public ItemStack getFinishedDish() {
		return items.get(OUTPUT_SLOT);
	}

	public int getIngredientCount() {
		int count = 0;
		for (int i = 0; i < INGREDIENT_SLOTS; i++) {
			if (!items.get(i).isEmpty()) {
				count++;
			}
		}
		return count;
	}

	public int getCookPercent() {
		return cookTotalTime <= 0 ? 0 : Math.min(100, (cookProgress * 100) / cookTotalTime);
	}

	public List<ItemStack> drainAllItems() {
		List<ItemStack> drained = new ArrayList<>();
		for (int i = 0; i < TOTAL_SLOTS; i++) {
			if (!items.get(i).isEmpty()) {
				drained.add(items.get(i));
				items.set(i, ItemStack.EMPTY);
			}
		}
		setChanged();
		return drained;
	}

	public boolean isHeated(Level level) {
		BlockState below = level.getBlockState(worldPosition.below());
		if (below.is(HomesteadTags.Blocks.HEAT_SOURCES)) {
			if (below.hasProperty(BlockStateProperties.LIT)) {
				return below.getValue(BlockStateProperties.LIT);
			}
			return true;
		}
		if (below.getBlock() instanceof CampfireBlock) {
			return below.getValue(CampfireBlock.LIT);
		}
		return below.is(Blocks.MAGMA_BLOCK) || below.is(Blocks.FIRE) || below.is(Blocks.SOUL_FIRE);
	}

	protected boolean hasCozyHeatSource(Level level) {
		BlockState below = level.getBlockState(worldPosition.below());
		return below.is(HomesteadBlocks.COZY_STOVE)
				|| below.is(Blocks.CAMPFIRE)
				|| below.is(Blocks.SOUL_CAMPFIRE)
				|| below.is(Blocks.SMOKER);
	}

	public boolean hasAromaticIngredient() {
		for (int i = 0; i < INGREDIENT_SLOTS; i++) {
			ItemStack stack = items.get(i);
			if (stack.is(HomesteadItems.CULINARY_HERBS) || stack.is(HomesteadItems.DRIED_LAVENDER)) {
				return true;
			}
		}
		return false;
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, SkilletBlockEntity skillet) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return;
		}
		if (skillet.hasFinishedDish()) {
			if (skillet.cookProgress > 0) {
				skillet.cookProgress = 0;
				skillet.setChanged();
			}
			skillet.syncVisualState(false, true);
			return;
		}
		if (skillet.getIngredientCount() == 0 || !skillet.isHeated(level)) {
			if (skillet.cookProgress > 0) {
				skillet.cookProgress = 0;
				skillet.setChanged();
			}
			skillet.syncVisualState(false, false);
			return;
		}

		SkilletRecipeInput input = new SkilletRecipeInput(List.of(
				skillet.items.get(0),
				skillet.items.get(1),
				skillet.items.get(2)
		), skillet.isOven());
		Optional<RecipeHolder<SkilletRecipe>> match = serverLevel.recipeAccess()
				.getRecipeFor(HomesteadRecipes.SKILLET_TYPE, input, serverLevel);

		if (match.isEmpty()) {
			skillet.cookProgress = 0;
			skillet.syncVisualState(false, false);
			return;
		}

		SkilletRecipe recipe = match.get().value();
		skillet.cookTotalTime = Math.max(20, recipe.cookTime());
		skillet.cookProgress++;
		skillet.syncVisualState(true, false);

		if (skillet.cookProgress % 16 == 0) {
			serverLevel.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, 2, 0.14, 0.05, 0.14, 0.01);
		}
		if (skillet.cookProgress % 40 == 0) {
			serverLevel.playSound(null, pos, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.45f, 1.3f);
		}

		if (skillet.cookProgress >= skillet.cookTotalTime) {
			ItemStack result = recipe.assemble(input);
			FoodQuality quality = skillet.determineQuality(serverLevel, recipe);
			result.set(HomesteadComponents.FOOD_QUALITY, quality);

			for (int i = 0; i < INGREDIENT_SLOTS; i++) {
				skillet.items.set(i, ItemStack.EMPTY);
			}
			skillet.items.set(OUTPUT_SLOT, result);
			skillet.cookProgress = 0;
			skillet.syncVisualState(false, true);
			skillet.syncToClient();

			serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.45, pos.getZ() + 0.5, 6, 0.22, 0.16, 0.22, 0.02);
			serverLevel.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, 1.25f);
		}
	}

	private FoodQuality determineQuality(ServerLevel level, SkilletRecipe recipe) {
		int score = 0;
		if (hasCozyHeatSource(level)) {
			score += 2;
		}
		if (hasAromaticIngredient()) {
			score += 2;
		}
		if (level.getRandom().nextInt(4) == 0) {
			score += 1;
		}
		if (recipe.artisanalEligible() && score >= 4) {
			return FoodQuality.ARTISANAL;
		}
		if (score >= 2) {
			return FoodQuality.COZY;
		}
		return FoodQuality.NORMAL;
	}

	private void syncVisualState(boolean cooking, boolean ready) {
		if (level != null) {
			BlockState state = getBlockState();
			if (state.getBlock() instanceof SkilletBlock
					&& (state.getValue(SkilletBlock.COOKING) != cooking || state.getValue(SkilletBlock.READY) != ready)) {
				level.setBlock(
						worldPosition,
						state.setValue(SkilletBlock.COOKING, cooking).setValue(SkilletBlock.READY, ready),
						Block.UPDATE_ALL
				);
			}
		}
	}

	private void syncToClient() {
		setChanged();
		if (level != null && !level.isClientSide()) {
			BlockState state = getBlockState();
			level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
		output.putInt("cook_progress", cookProgress);
		output.putInt("cook_total", cookTotalTime);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		for (int i = 0; i < TOTAL_SLOTS; i++) {
			items.set(i, ItemStack.EMPTY);
		}
		ContainerHelper.loadAllItems(input, items);
		this.cookProgress = Math.max(0, input.getIntOr("cook_progress", 0));
		this.cookTotalTime = Math.max(20, input.getIntOr("cook_total", 120));
	}

	@Override
	public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveWithoutMetadata(registries);
	}
}
