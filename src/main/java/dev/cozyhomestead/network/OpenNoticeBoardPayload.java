package dev.cozyhomestead.network;

import dev.cozyhomestead.HomesteadConstants;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

/**
 * Opens the Notice Board. Season, demand, events, and contest status are ordinals; -1 stands for none.
 *
 * @param events today's event and those of the following days
 */
public record OpenNoticeBoardPayload(
		BlockPos pos,
		int day,
		int season,
		int dayOfSeason,
		int demandToday,
		int demandTomorrow,
		List<Integer> events,
		int contestStatus,
		int fishCaught,
		List<Friend> friends
) implements CustomPacketPayload {
	public static final Type<OpenNoticeBoardPayload> TYPE = new Type<>(HomesteadConstants.id("open_notice_board"));

	public record Friend(String name, int points) {
		private static final StreamCodec<ByteBuf, Friend> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8, Friend::name,
				ByteBufCodecs.VAR_INT, Friend::points,
				Friend::new
		);
	}

	public static final StreamCodec<RegistryFriendlyByteBuf, OpenNoticeBoardPayload> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, OpenNoticeBoardPayload::pos,
			ByteBufCodecs.VAR_INT, OpenNoticeBoardPayload::day,
			ByteBufCodecs.VAR_INT, OpenNoticeBoardPayload::season,
			ByteBufCodecs.VAR_INT, OpenNoticeBoardPayload::dayOfSeason,
			ByteBufCodecs.VAR_INT, OpenNoticeBoardPayload::demandToday,
			ByteBufCodecs.VAR_INT, OpenNoticeBoardPayload::demandTomorrow,
			ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), OpenNoticeBoardPayload::events,
			ByteBufCodecs.VAR_INT, OpenNoticeBoardPayload::contestStatus,
			ByteBufCodecs.VAR_INT, OpenNoticeBoardPayload::fishCaught,
			Friend.STREAM_CODEC.apply(ByteBufCodecs.list()), OpenNoticeBoardPayload::friends,
			OpenNoticeBoardPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
