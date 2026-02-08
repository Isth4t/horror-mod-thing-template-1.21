package net.novaspec.horrormodthing;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.novaspec.horrormodthing.block.ModBlocks;
import net.novaspec.horrormodthing.item.ModItems;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import javax.net.ssl.HttpsURLConnection;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static java.lang.Integer.parseInt;
import static org.apache.commons.lang3.BooleanUtils.or;

public class HorrorModThing implements ModInitializer {
	public static final String MOD_ID = "horror-mod-thing";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public void sendstuff(String whattosend) throws IOException {
//		if (Objects.equals(whattosend, "sendpos")) {
//			String body = "{\"action\": \"" + whattosend + "\", }";
//		} else if (Objects.equals(whattosend, "remove")) {
//
//		}


		URL url = new URL("https://isthat.ro/api.php");
		HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
		conn.setRequestMethod("POST");
		conn.setDoOutput(true);
		conn.setRequestProperty("Content-Type", "application/json");
		conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/42.0.2311.135 Safari/537.36 Edge/12.246");

		try (DataOutputStream dos = new DataOutputStream(conn.getOutputStream())) {
			dos.writeBytes(body);
		} catch (IOException e) {
            throw new RuntimeException(e);
        }

        try (BufferedReader bf = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
			String line;
			while ((line = bf.readLine()) != null) {
				// System.out.println(line);
				HorrorModThing.LOGGER.info(line);
			}
		} catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

	public String getstuff() throws IOException {
		String body = "{\"action\": \"testing\"}";
		URL url = new URL("https://isthat.ro/positions.txt");
		HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
		conn.setRequestMethod("GET");
		conn.setDoOutput(true);
		conn.setRequestProperty("Content-Type", "application/json");
		conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/42.0.2311.135 Safari/537.36 Edge/12.246");

		try (DataOutputStream dos = new DataOutputStream(conn.getOutputStream())) {
			dos.writeBytes(body);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}

		try (BufferedReader bf = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
			StringBuilder everything = new StringBuilder();
			String line;
			while ((line = bf.readLine()) != null) {
				//System.out.println(line);
				everything.append(line + "\n");
			}
			return everything.toString();
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
		//return body;
	}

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
            try {
                sendstuff("hi");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			List<String[]> cache = List.of();

			if (server.getTicks() % 40 == 0) {
				try {
					String positions = getstuff();
					String[] splits = positions.split("\n");
					HorrorModThing.LOGGER.info(positions);
					HorrorModThing.LOGGER.info(Arrays.toString(splits));
					int i;
					for (i=0;i<splits.length;i++) {
						HorrorModThing.LOGGER.info("AAAAAAA");
						try {
							String g = splits[i];

							HorrorModThing.LOGGER.info(g);

							String[] properties = g.split(",");

							BlockState theblock = server.getOverworld().getBlockState(new BlockPos(parseInt(properties[0]), parseInt(properties[1]), parseInt(properties[2])));

							if (theblock.getBlock() != Blocks.AIR && theblock.getBlock() != Blocks.CAVE_AIR) {
								server.getOverworld().setBlockState(new BlockPos(parseInt(properties[0]), parseInt(properties[1]), parseInt(properties[2])), ModBlocks.REDACTED_BLOCK.getDefaultState());
							}

							//HorrorModThing.LOGGER.info(Arrays.toString(properties));
						} catch (Exception e) {
							throw new RuntimeException(e);
						}
					}
				} catch (IOException e) {
					throw new RuntimeException(e);
				}
			}
		});
	}
}