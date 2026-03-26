package com.chat.service;

import com.chat.model.Room;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory store for all chat rooms.
 * Seeded with a few default rooms on startup.
 */
@Service
public class RoomService {

    private final Map<String, Room> rooms = new ConcurrentHashMap<>();

    public RoomService() {
        // Seed default rooms
        create("general",  "General",    "Open discussion for everyone");
        create("tech",     "Tech Talk",  "Programming, tools, and all things tech");
        create("random",   "Random",     "Anything goes 🎲");
    }

    /** Create a room and store it. Returns the new Room. */
    public Room create(String id, String name, String description) {
        Room room = new Room(id, name, description);
        rooms.put(id, room);
        return room;
    }

    /** Create a room with an auto-generated slug from the name. */
    public Room create(String name, String description) {
        String id = toSlug(name) + "-" + Long.toHexString(System.currentTimeMillis()).substring(5);
        return create(id, name, description);
    }

    public Optional<Room> findById(String id) {
        return Optional.ofNullable(rooms.get(id));
    }

    public Collection<Room> findAll() {
        return rooms.values();
    }

    public boolean exists(String id) {
        return rooms.containsKey(id);
    }

    // ── Helpers ─────────────────────────────────────────────────────────────

    private static String toSlug(String name) {
        return name.toLowerCase()
                   .replaceAll("[^a-z0-9]+", "-")
                   .replaceAll("^-|-$", "");
    }
}
