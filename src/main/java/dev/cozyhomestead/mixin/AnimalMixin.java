package dev.cozyhomestead.mixin;

import dev.cozyhomestead.pet.cat.CatBreeding;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.feline.Cat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Real births only: spawn eggs also ask a parent for offspring, but never finalize a breeding. */
@Mixin(Animal.class)
public abstract class AnimalMixin {
	@Inject(method = "finalizeSpawnChildFromBreeding", at = @At("HEAD"))
	private void cozyhomestead$welcomeKitten(ServerLevel level, Animal partner, AgeableMob offspring, CallbackInfo ci) {
		if ((Object) this instanceof Cat mother && partner instanceof Cat father && offspring instanceof Cat kitten && mother.isTame()) {
			CatBreeding.onBirth(mother, father, kitten);
		}
	}
}
