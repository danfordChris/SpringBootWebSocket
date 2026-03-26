package com.chat.controller;

import com.chat.model.Room;
import com.chat.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * REST API for room management.
 *
 * GET  /api/rooms          – list all rooms
 * POST /api/rooms          – create a new room
 * GET  /api/rooms/{id}     – get a single room
 */
@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    @Autowired
    private RoomService roomService;

    @GetMapping
    public List<Map<String, Object>> listRooms() {
        return roomService.findAll().stream()
                .sorted(Comparator.comparing(Room::getName))
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getRoom(@PathVariable String id) {
        return roomService.findById(id)
                .map(r -> ResponseEntity.ok(toDto(r)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createRoom(@RequestBody Map<String, String> body) {
        String name = body.getOrDefault("name", "").trim();
        String desc = body.getOrDefault("description", "").trim();

        if (name.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Room name is required"));
        }
        if (name.length() > 32) {
            return ResponseEntity.badRequest().body(Map.of("error", "Name must be 32 chars or fewer"));
        }

        Room room = roomService.create(name, desc);
        return ResponseEntity.ok(toDto(room));
    }

    private Map<String, Object> toDto(Room room) {
        Map<String, Object> dto = new LinkedHashMap<>();
        dto.put("id",          room.getId());
        dto.put("name",        room.getName());
        dto.put("description", room.getDescription());
        dto.put("memberCount", room.getMemberCount());
        return dto;
    }
}
