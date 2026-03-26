package com.chat.model;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Represents a chat room.
 * Members are tracked in a thread-safe Set so the online count is always live.
 */
public class Room {

    private String id;           // UUID slug
    private String name;         // Display name
    private String description;
    private LocalDateTime createdAt;

    // Usernames currently in this room (WebSocket session based)
    private final Set<String> members = ConcurrentHashMap.newKeySet();

    public Room() {}

    public Room(String id, String name, String description) {
        this.id          = id;
        this.name        = name;
        this.description = description;
        this.createdAt   = LocalDateTime.now();
    }

    // ── Membership helpers ──────────────────────────────────────────────────

    public void addMember(String username)    { members.add(username); }
    public void removeMember(String username) { members.remove(username); }
    public int  getMemberCount()              { return members.size(); }
    public Set<String> getMembers()           { return Collections.unmodifiableSet(members); }

    // ── Getters & Setters ───────────────────────────────────────────────────

    public String getId()            { return id; }
    public void   setId(String id)   { this.id = id; }

    public String getName()              { return name; }
    public void   setName(String name)   { this.name = name; }

    public String getDescription()                   { return description; }
    public void   setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt()                      { return createdAt; }
    public void          setCreatedAt(LocalDateTime created) { this.createdAt = created; }
}
