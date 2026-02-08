package net.novaspec.horrormodthing;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.server.MinecraftServer;

import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.novaspec.horrormodthing.block.ModBlocks;
import net.novaspec.horrormodthing.item.ModItems;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public class HorrorModThing implements ModInitializer {
	public static final String MOD_ID = "horror-mod-thing";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModItems.registerModItems();
		ModBlocks.registerModBlocks();

		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			if (client.player != null) {
				HorrorModThing.LOGGER.info("yippee");
			}
		});

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			server.getOverworld().setBlockState(new BlockPos(0, 150, 0), ModBlocks.REDACTED_BLOCK.getDefaultState());
		});
	}
}