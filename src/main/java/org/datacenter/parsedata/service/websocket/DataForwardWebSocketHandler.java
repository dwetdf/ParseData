package org.datacenter.parsedata.service.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.Set;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

@Slf4j
@Component
public class DataForwardWebSocketHandler extends TextWebSocketHandler {

    private final Set<WebSocketSession> sessions = new CopyOnWriteArraySet<>();
    private final Lock broadcastLock = new ReentrantLock();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
        log.info("New client connected: {}", session.getId());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, org.springframework.web.socket.CloseStatus status) {
        sessions.remove(session);
        log.info("Client disconnected: {}", session.getId());
    }

    public void broadcast(String message) {
        if (message == null || message.isEmpty()) {
            log.warn("Attempted to broadcast null or empty message");
            return;
        }

        broadcastLock.lock();
        try {
            log.debug("Broadcasting message: {}", message);
            for (WebSocketSession session : sessions) {
                sendMessageToSession(session, message);
            }
        } finally {
            broadcastLock.unlock();
        }
    }

    private void sendMessageToSession(WebSocketSession session, String message) {
        if (session == null || !session.isOpen()) {
            return;
        }

        try {
            synchronized (session) {
                session.sendMessage(new TextMessage(message));
            }
        } catch (IOException e) {
            log.error("Failed to send message to session {}: {}", session.getId(), e.getMessage());
            try {
                session.close();
            } catch (IOException ex) {
                log.error("Failed to close broken session {}", session.getId(), ex);
            } finally {
                sessions.remove(session);
            }
        } catch (IllegalStateException e) {
            log.warn("Session {} is in invalid state, removing it", session.getId());
            sessions.remove(session);
        }
    }
} 