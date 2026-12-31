package dev.cozyhomestead;

import dev.cozyhomestead.pet.cat.CatCareState;
import dev.cozyhomestead.shop.ShopLedgerData;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

/**
 * Fabric Data Attachments for entity-level state that persists across saves and syncs cleanly to clients.
 */
public final class HomesteadAttachments {
	public static final AttachmentType<CatCareState> CAT_CARE = AttachmentRegistry.create(
			HomesteadConstants.id("cat_care"),
			builder -> builder
					.initializer(() -> CatCareState.DEFAULT)
					.persistent(CatCareState.CODEC)
					.syncWith(CatCareState.STREAM_CODEC, AttachmentSyncPredicate.all())
	);

	public static final AttachmentType<ShopLedgerData> SHOP_LEDGER = AttachmentRegistry.create(
			HomesteadConstants.id("shop_ledger"),
			builder -> builder
					.initializer(() -> ShopLedgerData.DEFAULT)
					.persistent(ShopLedgerData.CODEC)
					.copyOnDeath()
					.syncWith(ShopLedgerData.STREAM_CODEC, AttachmentSyncPredicate.targetOnly())
	);

	private HomesteadAttachments() {
	}

	public static void initialize() {
		HomesteadConstants.LOGGER.debug("Registered Cozy Homestead data attachments");
	}
}
