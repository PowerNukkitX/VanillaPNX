package org.powernukkitx.vanillagen;

import cn.nukkit.plugin.PluginBase;
import cn.nukkit.plugin.PluginManager;
import cn.nukkit.registry.RegisterException;
import cn.nukkit.registry.Registries;
import cn.nukkit.utils.Config;
import org.powernukkitx.vanillagen.listener.*;
import org.powernukkitx.vanillagen.generator.VanillaGenerateStage;
import org.powernukkitx.vanillagen.generator.VanillaGenerator;
import org.powernukkitx.vanillagen.server.PaperWrapper;

import java.io.File;
import java.io.IOException;

public class VanillaPNX extends PluginBase {

    private static VanillaPNX instance;

    private PaperWrapper wrapper;

    @Override
    public void onLoad() {
        instance = this;
        this.saveDefaultConfig();
        wrapper = new PaperWrapper(new File(getDataFolder(), "paper"));
        Config config = getConfig();
        int port = config.getInt("port", -1);
        if(port < 0) {
            wrapper.start();
        } else wrapper.setServer(port);
        while(getWrapper().getSocket() == null);
        try {
            Registries.GENERATE_STAGE.register(VanillaGenerateStage.NAME, VanillaGenerateStage.class);
            Registries.GENERATOR.register(VanillaGenerator.NAME, VanillaGenerator.class);
        } catch (RegisterException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onEnable() {
        PluginManager pluginManager = getServer().getPluginManager();
        pluginManager.registerEvents(new LevelLoadListener(), this);
        pluginManager.registerEvents(new ChunkLoadListener(), this);
        pluginManager.registerEvents(new PlayerLoginListener(), this);
        pluginManager.registerEvents(new ChunkUnloadListener(), this);
        pluginManager.registerEvents(new EntityDamageListener(), this);
        pluginManager.registerEvents(new ChunkSendManager(), this);
    }

    @Override
    public void onDisable() {
        wrapper.stop();
    }

    public static VanillaPNX get() {
        return instance;
    }

    public PaperWrapper getWrapper() {
        return wrapper;
    }

}
