package com.sistemasdistribuidos.chatcolegio.messaging;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import com.sistemasdistribuidos.chatcolegio.dto.SendMessageRequest;
import com.sistemasdistribuidos.chatcolegio.entity.Mensaje;
import com.sistemasdistribuidos.chatcolegio.service.MensajeService;

import lombok.RequiredArgsConstructor;

/**
 * Dispatcher local (modo demo sin RabbitMQ externo): persiste inmediatamente y difunde
 * por WebSocket STOMP a los clientes suscritos al hilo.
 */
@Component
@ConditionalOnProperty(name = "chat.broker.type", havingValue = "local", matchIfMissing = true)
@RequiredArgsConstructor
public class DirectChatDispatcher implements ChatMessageDispatcher {

    private final MensajeService mensajeService;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public Mensaje dispatch(SendMessageRequest request) {
        Mensaje guardado = mensajeService.persistirMensajeDistribuido(request);
        messagingTemplate.convertAndSend("/topic/conversations/" + request.getConversationId(), guardado);
        return guardado;
    }

    @Override
    public String getBrokerMode() {
        return "LOCAL_STOMP";
    }
}
