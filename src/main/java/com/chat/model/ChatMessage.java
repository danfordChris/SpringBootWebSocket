package com.chat.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

public class ChatMessage {

    public enum MessageType { CHAT, JOIN, LEAVE }

    private MessageType type;
    private String content;
    private String sender;
    private String roomId;

    @JsonFormat(pattern = "HH:mm")
    private LocalDateTime timestamp;

    public ChatMessage() { this.timestamp = LocalDateTime.now(); }

    public ChatMessage(MessageType type, String content, String sender, String roomId) {
        this.type = type; this.content = content;
        this.sender = sender; this.roomId = roomId;
        this.timestamp = LocalDateTime.now();
    }

    public MessageType getType()    { return type; }
    public void setType(MessageType t) { this.type = t; }
    public String getContent()      { return content; }
    public void setContent(String c) { this.content = c; }
    public String getSender()       { return sender; }
    public void setSender(String s)  { this.sender = s; }
    public String getRoomId()        { return roomId; }
    public void setRoomId(String r)  { this.roomId = r; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime ts) { this.timestamp = ts; }
}
