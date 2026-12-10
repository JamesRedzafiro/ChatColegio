package com.sistemasdistribuidos.chatcolegio.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import com.sistemasdistribuidos.chatcolegio.config.RabbitMQConfig;
import com.sistemasdistribuidos.chatcolegio.dto.SendMessageRequest;
import com.sistemasdistribuidos.chatcolegio.entity.Mensaje;
import com.sistemasdistribuidos.chatcolegio.service.MensajeService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

/**
 * Dispatcher distribuido sobre RabbitMQ (AMQP): publica el evento en chat.exchange,
 * lo consume asíncronamente en chat.messages.queue, persiste idempotentemente en PostgreSQL
 * y difunde el resultado en tiempo real vía WebSocket STOMP.
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "chat.broker.type", havingValue = "rabbitmq")
@RequiredArgsConstructor
public class RabbitMqChatDispatcher implements ChatMessageDispatcher {

    private final RabbitTemplate rabbitTemplate;
    private final MensajeService mensajeService;
    private final SimpMessagingTemplate messagingTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public Mensaje dispatch(SendMessageRequest request) {
        try {
            String payload = objectMapper.writeValueAsString(request);
            rabbitTemplate.convertAndSend(RabbitMQConfig.CHAT_EXCHANGE, RabbitMQConfig.CHAT_ROUTING_KEY, payload);
            log.debug("Mensaje publicado en RabbitMQ exchange={} conv={}", RabbitMQConfig.CHAT_EXCHANGE, request.getConversationId());
            return null;
        } catch (Exception e) {
            log.warn("Fallo publicando en RabbitMQ ({}), aplicando persistencia directa de contingencia", e.getMessage());
            Mensaje fallback = mensajeService.persistirMensajeDistribuido(request);
            messagingTemplate.convertAndSend("/topic/conversations/" + request.getConversationId(), fallback);
            return fallback;
        }
    }

    @RabbitListener(queues = RabbitMQConfig.CHAT_MESSAGES_QUEUE)
    public void onMessageFromQueue(String jsonPayload) {
        try {
            SendMessageRequest req = objectMapper.readValue(jsonPayload, SendMessageRequest.class);
            Mensaje persisted = mensajeService.persistirMensajeDistribuido(req);
            messagingTemplate.convertAndSend("/topic/conversations/" + req.getConversationId(), persisted);
        } catch (Exception e) {
            log.error("Error procesando mensaje desde RabbitMQ: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getBrokerMode() {
        return "RABBITMQ_AMQP";
    }
}
