/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.economy;

import com.spektrsoyuz.economy.controller.ConfigController;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main class for the plugin.
 *
 * @since 1.0.0
 */
public final class EconomyPlugin extends JavaPlugin {

    private final ConfigController configController = new ConfigController(this);

    // Called when this plugin is enabled
    @Override
    public void onEnable() {
        this.configController.init();
    }

    // Called when this plugin is disabled
    @Override
    public void onDisable() {

    }

}