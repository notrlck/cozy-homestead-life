package dev.cozyhomestead.client;

import dev.cozyhomestead.pet.hamster.HamsterVariant;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class HamsterRenderState extends LivingEntityRenderState {
	public HamsterVariant variant = HamsterVariant.GOLDEN;
	public boolean sitting = false;
	public boolean sleeping = false;
	public boolean eating = false;
	public boolean running = false;
}
