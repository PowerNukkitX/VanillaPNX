package org.powernukkitx.vanillagen.listener;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerLoadEvent;
import org.powernukkitx.vanillagen.PaperBridge;
import org.powernukkitx.vanillagen.utils.WorldInfo;

import java.util.concurrent.TimeUnit;

public class ServerLoadListener implements Listener {

    @Getter
    private static boolean loaded = false;

    @EventHandler
    public void onServerLoad(ServerLoadEvent event) throws InterruptedException {

        if(!PaperBridge.get().getConfiguration().getBoolean("standalone")) {
            int failed = 0;
            while(PaperBridge.get().getSocket().getServer() == null) {
                TimeUnit.MILLISECONDS.sleep(500);
                failed++;
                if(failed < 40) {
                    PaperBridge.get().getLogger().warning("Did not receive ClientHello from PowerNukkitX server. Expected it " + failed * 500 + " milliseconds ago.");
                } else {
                    PaperBridge.get().getLogger().warning("Did not receive ClientHello from PowerNukkitX server in the past 20 seconds. Shutting down paper server...");
                    Bukkit.getServer().shutdown();
                }
            }
        }

        for(WorldInfo info : PaperBridge.get().getSocket().getServer().getWorlds().values()) {
            info.getWorld();
        }
        loaded = true;
    }

}
