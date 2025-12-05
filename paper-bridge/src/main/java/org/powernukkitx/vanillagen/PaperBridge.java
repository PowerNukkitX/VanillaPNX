package org.powernukkitx.vanillagen;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.powernukkitx.vanillagen.listener.ChunkPopulateListener;
import org.powernukkitx.vanillagen.listener.ChunkUnloadListener;
import org.powernukkitx.vanillagen.listener.ServerLoadListener;
import org.powernukkitx.vanillagen.socket.PaperNettyImpl;
import org.powernukkitx.vanillagen.utils.WorldInfo;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

public final class PaperBridge extends JavaPlugin {

    @Getter
    public FileConfiguration configuration;

    private static PaperBridge instance;

    @Getter
    private PaperNettyImpl socket;

    @Override
    public void onLoad() {
        instance = this;
        saveDefaultConfig();
        this.configuration = this.getConfig();
        for(int port = Bukkit.getPort()+1; port < 0xFFFF; port++) {
            try {
                socket = new PaperNettyImpl(port);
                while(!socket.isAlive());
                PaperBridge.get().getLogger().info("PNXSocketPortInfo=" + port + ";");
                break;
            } catch (Exception e){}
        }
    }

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(new ServerLoadListener(), this);
        getServer().getPluginManager().registerEvents(new ChunkUnloadListener(), this);
        getServer().getPluginManager().registerEvents(new ChunkPopulateListener(), this);
        new BukkitRunnable() {
            @Override
            public void run() {

                for(WorldInfo info : socket.getServer().getWorlds().values()) {
                    info.tick();
                }
            }
        }.runTaskTimer(this, 0, 5);

    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    public static PaperBridge get() {
        return instance;
    }
}
