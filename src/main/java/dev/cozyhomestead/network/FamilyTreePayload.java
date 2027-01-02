package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadConstants;
import dev.cozyhomestead.pet.cat.CatFamily;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.feline.Cat;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Everything the family tree screen shows. Siblings are only known while a parent is loaded. */
public record FamilyTreePayload(
		CatFamily.Kin cat,
		int generation,
		Optional<CatFamily.Parent> mother,
		Optional<CatFamily.Parent> father,
		List<CatFamily.Kin> siblings,
		List<CatFamily.Kin> children
) implements CustomPacketPayload {
	private static final double VIEW_RANGE = 64.0;

	public static final Type<FamilyTreePayload> TYPE = new Type<>(HomesteadConstants.id("family_tree"));
	public static final StreamCodec<RegistryFriendlyByteBuf, FamilyTreePayload> STREAM_CODEC = StreamCodec.composite(
			CatFamily.Kin.STREAM_CODEC, FamilyTreePayload::cat,
			ByteBufCodecs.VAR_INT, FamilyTreePayload::generation,
			ByteBufCodecs.optional(CatFamily.Parent.STREAM_CODEC), FamilyTreePayload::mother,
			ByteBufCodecs.optional(CatFamily.Parent.STREAM_CODEC), FamilyTreePayload::father,
			CatFamily.Kin.STREAM_CODEC.apply(ByteBufCodecs.list()), FamilyTreePayload::siblings,
			CatFamily.Kin.STREAM_CODEC.apply(ByteBufCodecs.list()), FamilyTreePayload::children,
			FamilyTreePayload::new
	);

	public static void sendTo(ServerPlayer player, int catEntityId) {
		if (player.level().getEntity(catEntityId) instanceof Cat cat && cat.distanceToSqr(player) <= VIEW_RANGE * VIEW_RANGE) {
			ServerPlayNetworking.send(player, of(cat, player.level()));
		}
	}

	private static FamilyTreePayload of(Cat cat, ServerLevel level) {
		CatFamily family = CatFamily.of(cat);
		Map<UUID, CatFamily.Kin> siblings = new LinkedHashMap<>();
		addChildren(siblings, family.mother(), level);
		addChildren(siblings, family.father(), level);
		siblings.remove(cat.getUUID());
		return new FamilyTreePayload(
				CatFamily.Kin.of(cat),
				family.generation(),
				family.mother().map(parent -> current(parent, level)),
				family.father().map(parent -> current(parent, level)),
				List.copyOf(siblings.values()),
				family.children().stream().map(kin -> current(kin, level)).toList()
		);
	}

	private static void addChildren(Map<UUID, CatFamily.Kin> siblings, Optional<CatFamily.Parent> parent, ServerLevel level) {
		if (parent.isPresent() && level.getEntity(parent.get().cat().id()) instanceof Cat loaded) {
			CatFamily.of(loaded).children().forEach(kin -> siblings.put(kin.id(), current(kin, level)));
		}
	}

	private static CatFamily.Parent current(CatFamily.Parent parent, ServerLevel level) {
		return new CatFamily.Parent(
				current(parent.cat(), level),
				parent.mother().map(kin -> current(kin, level)),
				parent.father().map(kin -> current(kin, level))
		);
	}

	/** A relative that is around shows its present name instead of the recorded one. */
	private static CatFamily.Kin current(CatFamily.Kin kin, ServerLevel level) {
		return level.getEntity(kin.id()) instanceof Cat loaded ? CatFamily.Kin.of(loaded) : kin;
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
