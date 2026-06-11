package com.padawan.ticketsystem;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class Database {

    private final File dbFile;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public Database(File dataFolder) {
        this.dbFile = new File(dataFolder, "tickets.db");
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
        initTable();
    }

    private Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException(e);
        }
        return DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath());
    }

    private void initTable() {
        executor.submit(() -> {
            try (Connection conn = getConnection();
                 Statement stmt = conn.createStatement()) {
                stmt.execute("CREATE TABLE IF NOT EXISTS tickets (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "uuid TEXT NOT NULL," +
                        "message TEXT NOT NULL," +
                        "status TEXT NOT NULL" +
                        ")");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
    }

    public CompletableFuture<Void> createTicket(UUID uuid, String message) {
        return CompletableFuture.runAsync(() -> {
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement("INSERT INTO tickets (uuid, message, status) VALUES (?, ?, 'OPEN')")) {
                ps.setString(1, uuid.toString());
                ps.setString(2, message);
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }, executor);
    }

    public CompletableFuture<List<Ticket>> getTickets(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            List<Ticket> tickets = new ArrayList<>();
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT id, uuid, message, status FROM tickets WHERE uuid = ?")) {
                ps.setString(1, uuid.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        tickets.add(new Ticket(
                                rs.getInt("id"),
                                UUID.fromString(rs.getString("uuid")),
                                rs.getString("message"),
                                rs.getString("status")
                        ));
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            return tickets;
        }, executor);
    }

    public CompletableFuture<List<Ticket>> getAllTickets() {
        return CompletableFuture.supplyAsync(() -> {
            List<Ticket> tickets = new ArrayList<>();
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT id, uuid, message, status FROM tickets")) {
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        tickets.add(new Ticket(
                                rs.getInt("id"),
                                UUID.fromString(rs.getString("uuid")),
                                rs.getString("message"),
                                rs.getString("status")
                        ));
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            return tickets;
        }, executor);
    }

    public CompletableFuture<Boolean> closeTicket(int id) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement("UPDATE tickets SET status = 'CLOSED' WHERE id = ?")) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }, executor);
    }

    public void close() {
        executor.shutdown();
    }
}
