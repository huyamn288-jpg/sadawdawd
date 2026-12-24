package com.example;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExampleMod implements ModInitializer {
	public static final String MOD_ID = "blackhole";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final Item BH_REMOTE = Registry.register(
			BuiltInRegistries.ITEM,
			ResourceLocation.fromNamespaceAndPath(MOD_ID, "bh_remote"),
			new BlackHoleRemoteItem(new Item.Properties().stacksTo(1))
	);

	// Flat sprites used by the black hole
	public static final Item BH_CORE = registerSprite("bh_core");
	public static final Item BH_SPHERE3D = registerSprite("bh_sphere3d");
	public static final Item BH_RING = registerSprite("bh_ring");
	public static final Item BH_HALO = registerSprite("bh_halo");
	public static final Item BH_DISK = registerSprite("bh_disk");
	public static final Item BH_TORUS = registerSprite("bh_torus");

	private static Item registerSprite(String name) {
		return Registry.register(BuiltInRegistries.ITEM,
				ResourceLocation.fromNamespaceAndPath(MOD_ID, name),
				new Item(new Item.Properties()));
	}

	@Override
	public void onInitialize() {
		ServerTickEvents.END_SERVER_TICK.register(BlackHole::tick);
		LOGGER.info("Black Hole loaded!");
	}
}
