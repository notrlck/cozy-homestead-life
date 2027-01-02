package dev.cozyhomestead.pet.cat;

import dev.cozyhomestead.HomesteadAttachments;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/** Shows the requested trick, facing the owner. A cat that was told to sit gets up for it and sits down again. */
public final class PerformTrickGoal extends Goal {
	private final Cat cat;
	private @Nullable CatTrick trick;
	private int ticks;

	public PerformTrickGoal(Cat cat) {
		this.cat = cat;
		this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
	}

	@Override
	public boolean canUse() {
		return cat.hasAttached(HomesteadAttachments.REQUESTED_TRICK);
	}

	@Override
	public boolean canContinueToUse() {
		return trick != null && ticks < trick.duration();
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void start() {
		trick = cat.removeAttached(HomesteadAttachments.REQUESTED_TRICK);
		ticks = 0;
		cat.getNavigation().stop();
		cat.setInSittingPose(false);
		cat.setLying(false);
	}

	@Override
	public void tick() {
		if (trick == null) {
			return;
		}
		ticks++;
		LivingEntity owner = cat.getOwner();
		if (owner != null) {
			Vec3 toOwner = owner.position().subtract(cat.position());
			float yaw = (float) (Mth.atan2(toOwner.z, toOwner.x) * Mth.RAD_TO_DEG) - 90.0f;
			cat.setYRot(yaw);
			cat.setYBodyRot(yaw);
			cat.setYHeadRot(yaw);
		}
		cat.setAttached(HomesteadAttachments.CAT_ACTION, trick.action());
	}

	@Override
	public void stop() {
		trick = null;
		cat.setAttached(HomesteadAttachments.CAT_ACTION, CatAction.NONE);
	}
}
