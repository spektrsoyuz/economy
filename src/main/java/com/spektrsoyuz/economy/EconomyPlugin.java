/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.economy;

import com.spektrsoyuz.economy.controller.AccountController;
import com.spektrsoyuz.economy.controller.ConfigController;
import com.spektrsoyuz.economy.controller.DataController;
import com.spektrsoyuz.economy.repository.AccountRepository;
import com.spektrsoyuz.economy.repository.TransactionRepository;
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

        this.accountController.init();
    }

    // Called when this plugin is disabled
    @Override
    public void onDisable() {
        this.dataController.close();
    }

}