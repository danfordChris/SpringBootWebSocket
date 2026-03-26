package com.chat.controller;

import com.chat.model.ChatMessage;
import com.chat.model.Room;
import com.chat.service.RoomService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

/**
 * Handles room-scoped STOMP messages.
 *
 *  Client SEND  /app/chat.send/{roomId}     → broadcast to /topic/room/{roomId}
 *  Client SEND  /app/chat.join/{roomId}     → broadcast to /topic/room/{roomId}
 */
@Controller
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    @Autowired private RoomService roomService;
    @Autowired private SimpMessagingTemplate broker;

    /** Regular chat message in a room */
    @MessageMapping("/chat.send/{roomId}")
    public void sendMessage(@DestinationVariable String roomId,
                            @Payload ChatMessage message) {

        if (!roomService.exists(roomId)) return;

        message.setType(ChatMessage.MessageType.CHAT);
        message.setRoomId(roomId);
        log.info("[{}] {}: {}", roomId, message.getSender(), message.getContent());
        broker.convertAndSend("/topic/room/" + roomId, message);
    }

    /** User joins a room */
    @MessageMapping("/chat.join/{roomId}")
    public void joinRoom(@DestinationVariable String roomId,
                         @Payload ChatMessage message,
                         SimpMessageHeaderAccessor accessor) {

        Room room = roomService.findById(roomId).orElse(null);
        if (room == null) return;

        String username = message.getSender();
        room.addMember(username);

        // Remember which rooms this session is in → used on disconnect
        @SuppressWarnings("unchecked")
        java.util.Set<String> rooms = (java.util.Set<String>)
            accessor.getSessionAttributes().computeIfAbsent(
                "rooms", k -> new java.util.HashSet<>());
        rooms.add(roomId);
        accessor.getSessionAttributes().put("username", username);

        log.info("[{}] {} joined (online: {})", roomId, username, room.getMemberCount());

        ChatMessage joinMsg = new ChatMessage(
            ChatMessage.MessageType.JOIN,
            username + " joined",
            username, roomId
        );
        broker.convertAndSend("/topic/room/" + roomId, joinMsg);

        // Send updated member count to the room meta topic
        broker.convertAndSend("/topic/room/" + roomId + "/meta",
            java.util.Map.of("memberCount", room.getMemberCount()));
    }

    /** User leaves a room intentionally (tab switch or explicit leave) */
    @MessageMapping("/chat.leave/{roomId}")
    public void leaveRoom(@DestinationVariable String roomId,
                          @Payload ChatMessage message) {

        Room room = roomService.findById(roomId).orElse(null);
        if (room == null) return;

        String username = message.getSender();
        room.removeMember(username);

        ChatMessage leaveMsg = new ChatMessage(
            ChatMessage.MessageType.LEAVE,
            username + " left",
            username, roomId
        );
        broker.convertAndSend("/topic/room/" + roomId, leaveMsg);
        broker.convertAndSend("/topic/room/" + roomId + "/meta",
            java.util.Map.of("memberCount", room.getMemberCount()));
    }
}
