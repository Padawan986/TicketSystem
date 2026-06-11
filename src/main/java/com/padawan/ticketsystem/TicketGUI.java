package com.padawan.ticketsystem;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class TicketGUI {

    public static void open(Player player) {
        Inventory inventory = Bukkit.createInventory(
                new TicketInventoryHolder(),
                27,
                MiniMessage.miniMessage().deserialize("<gold><bold>Support-Ticket System")
        );

        ItemStack createItem = new ItemStack(Material.PAPER);
        ItemMeta createMeta = createItem.getItemMeta();
        createMeta.displayName(MiniMessage.miniMessage().deserialize("<green><bold>Neues Ticket erstellen"));
        createItem.setItemMeta(createMeta);

        ItemStack viewItem = new ItemStack(Material.BOOK);
        ItemMeta viewMeta = viewItem.getItemMeta();
        viewMeta.displayName(MiniMessage.miniMessage().deserialize("<yellow><bold>Meine Tickets ansehen"));
        viewItem.setItemMeta(viewMeta);

        ItemStack closeItem = new ItemStack(Material.BARRIER);
        ItemMeta closeMeta = closeItem.getItemMeta();
        closeMeta.displayName(MiniMessage.miniMessage().deserialize("<red><bold>Schließen"));
        closeItem.setItemMeta(closeMeta);

        inventory.setItem(11, createItem);
        inventory.setItem(15, viewItem);
        inventory.setItem(22, closeItem);

        player.openInventory(inventory);
    }
}
