package com.padawan.ticketsystem;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import java.util.UUID;

public final class TicketListener implements Listener {

    private final TicketSystemPlugin plugin;

    public TicketListener(TicketSystemPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof TicketInventoryHolder)) {
            return;
        }
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        int slot = event.getRawSlot();
        if (slot == 11) {
            player.closeInventory();
            plugin.getPendingTickets().put(player.getUniqueId(), true);
            player.sendMessage(MiniMessage.miniMessage().deserialize("<yellow>Bitte schreibe deine Ticket-Nachricht in den Chat:"));
        } else if (slot == 15) {
            player.closeInventory();
            player.sendMessage(MiniMessage.miniMessage().deserialize("<yellow>Lade deine Tickets..."));
            plugin.getDatabase().getTickets(player.getUniqueId()).thenAccept(tickets -> {
                if (tickets.isEmpty()) {
                    player.sendMessage(MiniMessage.miniMessage().deserialize("<red>Du hast keine Tickets."));
                    return;
                }
                player.sendMessage(MiniMessage.miniMessage().deserialize("<gold>Deine Tickets:"));
                for (Ticket ticket : tickets) {
                    player.sendMessage(MiniMessage.miniMessage().deserialize(
                            "<yellow>#" + ticket.id() + " <gray>| <white>" + ticket.message() + " <gray>| " +
                            (ticket.status().equals("OPEN") ? "<green>OFFEN" : "<red>GESCHLOSSEN")
                    ));
                }
            });
        } else if (slot == 22) {
            player.closeInventory();
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof TicketInventoryHolder) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        if (plugin.getPendingTickets().remove(uuid) != null) {
            event.setCancelled(true);
            String message = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(event.originalMessage());
            plugin.getDatabase().createTicket(uuid, message).thenAccept(v -> {
                player.sendMessage(MiniMessage.miniMessage().deserialize("<green>Dein Ticket wurde erfolgreich erstellt!"));
            });
        }
    }
}
