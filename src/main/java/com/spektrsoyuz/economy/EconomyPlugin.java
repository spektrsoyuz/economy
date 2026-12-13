/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.economy;

import com.spektrsoyuz.economy.controller.AccountController;
import com.spektrsoyuz.economy.controller.ConfigController;
import com.spektrsoyuz.economy.controller.DataController;
import com.spektrsoyuz.economy.listener.PlayerListener;
import com.spektrsoyuz.economy.repository.AccountRepository;
import com.spektrsoyuz.economy.repository.TransactionRepository;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.threadedregions.scheduler.AsyncScheduler;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main class for the plugin.
 *
 * @since 1.0.0
 */
public final class EconomyPlugin extends JavaPlugin {

    // Controllers
    @Getter
    private final AccountController accountController = new AccountController(this);
    @Getter
    private final ConfigController configController = new ConfigController(this);
    @Getter
    private final DataController dataController = new DataController(this);

    // Repositories
    @Getter
    private final AccountRepository accountRepository = new AccountRepository(this);
    @Getter
    private final TransactionRepository transactionRepository = new TransactionRepository(this);

    // Called when this plugin is enabled
    @Override
    public void onEnable() {
        this.configController.init();
        this.dataController.init();

        this.accountRepository.init();
        this.transactionRepository.init();

        // Check for Vault
        if (this.getServer().getPluginManager().getPlugin("Vault") == null) {
            this.getComponentLogger().error("Failed to get provider for Vault plugin, disabling plugin");
            this.getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.accountController.init();

        this.registerCommands();
        this.registerListeners();
        this.registerTasks();
    }

    // Called when this plugin is disabled
    @Override
    public void onDisable() {
        this.dataController.close();

        this.getServer().getGlobalRegionScheduler().cancelTasks(this);
    }

    // Registers commands
    private void registerCommands() {
        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            final Commands registrar = event.registrar();


        });
    }

    // Registers listeners
    private void registerListeners() {
        new PlayerListener(this).register();
    }

    // Registers tasks
    private void registerTasks() {
        final AsyncScheduler asyncScheduler = this.getServer().getAsyncScheduler();
    }

}