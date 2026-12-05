package com.example.modobozu.client;

import com.example.modobozu.ModObozu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = ModObozu.MODID, value = Dist.CLIENT)
public class ServerListHandler {

    // --- SERVER CONFIGURATION ---
    // Replace these with your server's details.
    private static final String SERVER_NAME = "Obóz";
    private static final String SERVER_IP = "laurel-lambda.tun.ply.gg";
    // ----------------------------

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof JoinMultiplayerScreen screen) {
            // Run on the next tick to ensure the screen's internal list is fully ready.
            Minecraft.getInstance().execute(() -> {
                addServerIfMissing(screen);
            });
        }
    }

    private static void addServerIfMissing(JoinMultiplayerScreen screen) {
        ServerList serverList = screen.getServers();
        if (serverList == null) {
            return;
        }

        // ServerList#get(String address) returns the ServerData for the
        // given address, or null if it doesn't exist. This is our duplicate check.
        ServerData existing = serverList.get(SERVER_IP);
        if (existing != null) {
            return; // Server already added.
        }

        // Create a new server entry.
        ServerData myServer = new ServerData(SERVER_NAME, SERVER_IP, ServerData.Type.OTHER);

        // >>> THE FIX <<<
        // In 1.21.1 the method is `add`, not `addServerData`.
        // The second parameter (`false`) means "do not hide this server from the list".
        serverList.add(myServer, false);

        // Save the updated list to disk so the entry persists.
        serverList.save();

        ModObozu.LOGGER.info("Added default server '{}' to the multiplayer list.", SERVER_NAME);
    }
}