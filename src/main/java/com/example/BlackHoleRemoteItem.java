package com.example;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class BlackHoleRemoteItem extends Item {

	private static final double SKY_HEIGHT = 300.0;
	private static final double FORWARD = 1000.0;

	public BlackHoleRemoteItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!(level instanceof ServerLevel sl) || !(player instanceof ServerPlayer sp)) {
			return InteractionResultHolder.success(stack);
		}

		Vec3 eye = sp.getEyePosition();
		Vec3 look = sp.getLookAngle();
		BlockHitResult hit = sl.clip(new ClipContext(
				eye, eye.add(look.scale(256.0)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, sp));

		if (hit.getType() != HitResult.Type.MISS) {
			Vec3 target = hit.getLocation();
			Vec3 flat = new Vec3(look.x, 0, look.z);
			if (flat.length() < 0.001) flat = new Vec3(0, 0, 1);
			flat = flat.normalize();
			Vec3 start = new Vec3(sp.getX() + flat.x * FORWARD, sp.getY() + SKY_HEIGHT, sp.getZ() + flat.z * FORWARD);
			BlackHole.spawn(sl, start, target, sp);
		}
		return InteractionResultHolder.success(stack);
	}
}
