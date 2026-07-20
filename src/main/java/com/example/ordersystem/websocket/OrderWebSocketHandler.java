package com.example.ordersystem.websocket;

import tools.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 订单 WebSocket 处理器 —— 收银端连接后,新订单/状态变更实时推送到所有收银端
 *
 * 连接地址: ws://host:8080/ws/orders
 */
@Slf4j
@Component
public class OrderWebSocketHandler extends TextWebSocketHandler {

    /** 当前所有连接的收银端会话 */
    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();
    private final ObjectMapper objectMapper;

    public OrderWebSocketHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
        log.info("收银端 WebSocket 连接: {},当前在线: {}", session.getId(), sessions.size());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);
        log.info("收银端 WebSocket 断开: {},当前在线: {}", session.getId(), sessions.size());
    }

    /**
     * 向所有收银端广播消息(新订单 / 状态变更)
     */
    public void broadcast(Object payload) {
        if (sessions.isEmpty()) {
            return;
        }
        try {
            String json = objectMapper.writeValueAsString(payload);
            TextMessage message = new TextMessage(json);
            for (WebSocketSession s : sessions) {
                if (s.isOpen()) {
                    try {
                        s.sendMessage(message);
                    } catch (IOException e) {
                        log.warn("推送失败 session={}: {}", s.getId(), e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            log.error("序列化推送消息失败", e);
        }
    }
}
