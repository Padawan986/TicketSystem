package com.padawan.ticketsystem;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class TicketCommand implements CommandExecutor {

    private final TicketSystemPlugin plugin;

    public TicketCommand(TicketSystemPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Nur Spieler können diesen Befehl nutzen.");
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("close") && player.hasPermission("ticketsystem.admin")) {
            if (args.length < 2) {
                player.sendMessage(MiniMessage.miniMessage().deserialize("<red>Benutzung: /ticket close <ID>"));
                return true;
            }
            try {
                int id = Integer.parseInt(args[1]);
                plugin.getDatabase().closeTicket(id).thenAccept(success -> {
                    if (success) {
                        player.sendMessage(MiniMessage.miniMessage().deserialize("<green>Ticket #" + id + " wurde geschlossen."));
                    } else {
                        player.sendMessage(MiniMessage.miniMessage().deserialize("<red>Ticket #" + id + " wurde nicht gefunden."));
                    }
                });
            } catch (NumberFormatException e) {
                player.sendMessage(MiniMessage.miniMessage().deserialize("<red>Ungültige Ticket-ID."));
            }
            return true;
        }

        TicketGUI.open(player);
        return true;
    }
}
