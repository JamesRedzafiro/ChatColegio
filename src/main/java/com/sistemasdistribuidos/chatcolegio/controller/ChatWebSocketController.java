package com.sistemasdistribuidos.chatcolegio.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

import com.sistemasdistribuidos.chatcolegio.dto.SendMessageRequest;
import com.sistemasdistribuidos.chatcolegio.messaging.ChatMessageDispatcher;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final ChatMessageDispatcher messageDispatcher;

    @MessageMapping("/chat.send")
    public void recibirMensaje(@Payload SendMessageRequest request) {
        if (request == null || request.getConversationId() == null || request.getContent() == null || request.getContent().isBlank()) {
            return;
        }
        log.debug("WS STOMP recibido: conv={} sender={} broker={}",
                request.getConversationId(), request.getSenderId(), messageDispatcher.getBrokerMode());
        messageDispatcher.dispatch(request);
    }
}
