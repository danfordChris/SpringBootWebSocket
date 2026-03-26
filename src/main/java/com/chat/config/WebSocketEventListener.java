package com.chat.config;

import com.chat.model.ChatMessage;
import com.chat.model.Room;
import com.chat.service.RoomService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.Map;
import java.util.Set;

@Component
public class WebSocketEventListener {

    private static final Logger log = LoggerFactory.getLogger(WebSocketEventListener.class);

    @Autowired private SimpMessagingTemplate broker;
    @Autowired private RoomService roomService;

    @EventListener
    public void onConnect(SessionConnectedEvent event) {
        log.debug("WebSocket session opened");
    }

    @SuppressWarnings("unchecked")
    @EventListener
    public void onDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor h = StompHeaderAccessor.wrap(event.getMessage());
        Map<String, Object> attrs = h.getSessionAttributes();
        if (attrs == null) return;

        String username = (String) attrs.get("username");
        Set<String> rooms = (Set<String>) attrs.get("rooms");

        if (username == null || rooms == null) return;

        // Broadcast LEAVE to every room this user was in
        for (String roomId : rooms) {
            Room room = roomService.findById(roomId).orElse(null);
            if (room == null) continue;

            room.removeMember(username);
            log.info("[{}] {} disconnected (online: {})", roomId, username, room.getMemberCount());

            ChatMessage leave = new ChatMessage(
                ChatMessage.MessageType.LEAVE,
                username + " left",
                username, roomId
            );
            broker.convertAndSend("/topic/room/" + roomId, leave);
            broker.convertAndSend("/topic/room/" + roomId + "/meta",
                Map.of("memberCount", room.getMemberCount()));
        }
    }
}
