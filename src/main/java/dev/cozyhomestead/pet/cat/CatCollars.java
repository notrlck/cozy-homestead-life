package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.HomesteadAttachments;
import dev.cozyhomestead.network.CollaredCatsPayload;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

/** Collars with name tags, and each owner's register of where their collared cats were last seen. */
public final class CatCollars {
	public static final int MAX_TRACKED = 32;
	private static final int UPDATE_INTERVAL = 100;

	private CatCollars() {
	}

	public static void initialize() {
		ServerEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
			if (entity instanceof Cat cat && isWorn(cat)) {
				if (cat.getRemovalReason() != null && cat.getRemovalReason().shouldDestroy()) {
					forget(cat);
				} else {
					track(cat);
				}
			}
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (entity instanceof Cat cat && cat.level() instanceof ServerLevel level) {
				ItemStack collar = cat.removeAttached(HomesteadAttachments.CAT_COLLAR);
				if (collar != null) {
					cat.spawnAtLocation(level, collar);
					forget(cat);
				}
			}
		});
	}

	public static boolean isWorn(Cat cat) {
		return cat.hasAttached(HomesteadAttachments.CAT_COLLAR);
	}

	static InteractionResult putOn(Cat cat, Player player, ItemStack stack) {
		if (cat.level().isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		if (!cat.isOwnedBy(player)) {
			player.sendOverlayMessage(Component.translatable("message.cozyhomestead.cat_collar.not_yours"));
			return InteractionResult.FAIL;
		}
		if (isWorn(cat)) {
			player.sendOverlayMessage(Component.translatable("message.cozyhomestead.cat_collar.already_worn", cat.getDisplayName()));
			return InteractionResult.FAIL;
		}
		Component engraved = stack.get(DataComponents.CUSTOM_NAME);
		if (engraved != null) {
			cat.setCustomName(engraved);
		}
		cat.setAttached(HomesteadAttachments.CAT_COLLAR, stack.copyWithCount(1));
		cat.setPersistenceRequired();
		stack.consume(1, player);
		refresh(cat);
		cat.playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 0.8f, 1.3f);
		player.sendOverlayMessage(Component.translatable("message.cozyhomestead.cat_collar.put_on", cat.getDisplayName()));
		return InteractionResult.SUCCESS;
	}

	/** Sneaking with shears takes the collar off. The cat keeps its name. */
	static InteractionResult tryTakeOff(Cat cat, Player player, ItemStack stack) {
		if (!stack.is(Items.SHEARS) || !player.isSecondaryUseActive() || !cat.isOwnedBy(player)) {
			return InteractionResult.PASS;
		}
		if (!(cat.level() instanceof ServerLevel level)) {
			return InteractionResult.SUCCESS;
		}
		ItemStack collar = cat.removeAttached(HomesteadAttachments.CAT_COLLAR);
		if (collar == null) {
			return InteractionResult.PASS;
		}
		cat.setCustomNameVisible(false);
		forget(cat);
		if (!player.getInventory().add(collar)) {
			cat.spawnAtLocation(level, collar);
		}
		cat.playSound(SoundEvents.SHEEP_SHEAR, 0.7f, 1.3f);
		player.sendOverlayMessage(Component.translatable("message.cozyhomestead.cat_collar.taken_off", cat.getDisplayName()));
		return InteractionResult.SUCCESS;
	}

	static void tick(Cat cat) {
		if (cat.tickCount % UPDATE_INTERVAL == 0 && isWorn(cat)) {
			refresh(cat);
		}
	}

	private static void refresh(Cat cat) {
		cat.setCustomNameVisible(cat.hasCustomName());
		track(cat);
	}

	private static @Nullable ServerPlayer onlineOwner(Cat cat) {
		return cat.level() instanceof ServerLevel level && cat.getOwnerReference() != null
				? level.getServer().getPlayerList().getPlayer(cat.getOwnerReference().getUUID())
				: null;
	}

	private static void track(Cat cat) {
		ServerPlayer owner = isWorn(cat) ? onlineOwner(cat) : null;
		if (owner == null) {
			return;
		}
		List<CollaredCat> tracked = withoutCat(owner, cat.getUUID());
		CollaredCat seen = CollaredCat.of(cat);
		if (tracked.size() >= MAX_TRACKED) {
			// Make room by dropping the cat missing for the longest time, but never one that is still around
			CollaredCat oldest = tracked.stream().min(Comparator.comparingLong(CollaredCat::seenAt)).orElseThrow();
			if (seen.seenAt() - oldest.seenAt() <= UPDATE_INTERVAL * 2L) {
				return;
			}
			tracked.remove(oldest);
		}
		tracked.add(seen);
		owner.setAttached(HomesteadAttachments.COLLARED_CATS, List.copyOf(tracked));
	}

	private static void forget(Cat cat) {
		ServerPlayer owner = onlineOwner(cat);
		if (owner != null) {
			owner.setAttached(HomesteadAttachments.COLLARED_CATS, List.copyOf(withoutCat(owner, cat.getUUID())));
		} else if (cat.level() instanceof ServerLevel level && cat.getOwnerReference() != null) {
			ServerLevel overworld = level.getServer().overworld();
			Map<UUID, List<UUID>> lost = new HashMap<>(overworld.getAttachedOrElse(HomesteadAttachments.CATS_LOST_WHILE_AWAY, Map.of()));
			lost.merge(cat.getOwnerReference().getUUID(), List.of(cat.getUUID()),
					(known, added) -> Stream.concat(known.stream(), added.stream()).distinct().toList());
			overworld.setAttached(HomesteadAttachments.CATS_LOST_WHILE_AWAY, Map.copyOf(lost));
		}
	}

	/** Takes cats off the list that died while the player was offline. */
	public static void onJoin(ServerPlayer player) {
		ServerLevel overworld = player.level().getServer().overworld();
		Map<UUID, List<UUID>> lost = new HashMap<>(overworld.getAttachedOrElse(HomesteadAttachments.CATS_LOST_WHILE_AWAY, Map.of()));
		List<UUID> mine = lost.remove(player.getUUID());
		if (mine == null) {
			return;
		}
		overworld.setAttached(HomesteadAttachments.CATS_LOST_WHILE_AWAY, Map.copyOf(lost));
		player.setAttached(HomesteadAttachments.COLLARED_CATS, player.getAttachedOrElse(HomesteadAttachments.COLLARED_CATS, List.of())
				.stream().filter(entry -> !mine.contains(entry.cat().id())).toList());
	}

	private static List<CollaredCat> withoutCat(ServerPlayer owner, UUID id) {
		List<CollaredCat> tracked = new ArrayList<>(owner.getAttachedOrElse(HomesteadAttachments.COLLARED_CATS, List.of()));
		tracked.removeIf(entry -> entry.cat().id().equals(id));
		return tracked;
	}

	public static boolean hasTracked(ServerPlayer player) {
		return !player.getAttachedOrElse(HomesteadAttachments.COLLARED_CATS, List.of()).isEmpty();
	}

	/** Opens the "find my cats" list, with exact positions for every cat that is loaded anywhere. */
	public static void openList(ServerPlayer player) {
		List<CollaredCatsPayload.Entry> entries = new ArrayList<>();
		for (CollaredCat known : player.getAttachedOrElse(HomesteadAttachments.COLLARED_CATS, List.of())) {
			Cat loaded = findLoaded(player, known.cat().id());
			if (loaded != null && !isWorn(loaded)) {
				forget(loaded);
				continue;
			}
			entries.add(new CollaredCatsPayload.Entry(loaded == null ? known : CollaredCat.of(loaded), loaded != null));
		}
		entries.sort(Comparator.comparing((CollaredCatsPayload.Entry entry) -> !entry.loaded())
				.thenComparing(entry -> entry.cat().cat().name()));
		ServerPlayNetworking.send(player, new CollaredCatsPayload(entries));
	}

	private static @Nullable Cat findLoaded(ServerPlayer player, UUID id) {
		for (ServerLevel level : player.level().getServer().getAllLevels()) {
			Entity entity = level.getEntity(id);
			if (entity instanceof Cat cat && cat.isAlive()) {
				return cat;
			}
		}
		return null;
	}
}
