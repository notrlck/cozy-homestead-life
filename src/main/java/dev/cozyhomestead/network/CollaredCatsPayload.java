package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadConstants;
import dev.cozyhomestead.pet.cat.CollaredCat;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

/** Opens the "find my cats" list. Entries that are not loaded show where the cat was last seen. */
public record CollaredCatsPayload(List<Entry> cats) implements CustomPacketPayload {
	public static final Type<CollaredCatsPayload> TYPE = new Type<>(HomesteadConstants.id("collared_cats"));
	public static final StreamCodec<RegistryFriendlyByteBuf, CollaredCatsPayload> STREAM_CODEC =
			Entry.STREAM_CODEC.apply(ByteBufCodecs.list()).map(CollaredCatsPayload::new, CollaredCatsPayload::cats).cast();

	public record Entry(CollaredCat cat, boolean loaded) {
		private static final StreamCodec<ByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
				CollaredCat.STREAM_CODEC, Entry::cat,
				ByteBufCodecs.BOOL, Entry::loaded,
				Entry::new
		);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
