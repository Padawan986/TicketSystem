package com.padawan.ticketsystem;

import org.bukkit.plugin.java.JavaPlugin;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class TicketSystemPlugin extends JavaPlugin {

    private Database database;
    private final Map<UUID, Boolean> pendingTickets = new ConcurrentHashMap<>();

    @Override
    public void onEnable() {
        database = new Database(getDataFolder());

        getCommand("ticket").setExecutor(new TicketCommand(this));
        getServer().getPluginManager().registerEvents(new TicketListener(this), this);
    }

    @Override
    public void onDisable() {
        if (database != null) {
            database.close();
        }
    }

    public Database getDatabase() {
        return database;
    }

    public Map<UUID, Boolean> getPendingTickets() {
        return pendingTickets;
    }
}
