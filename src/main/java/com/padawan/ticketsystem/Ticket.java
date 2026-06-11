package com.padawan.ticketsystem;

import java.util.UUID;

public record Ticket(int id, UUID playerUuid, String message, String status) {}
