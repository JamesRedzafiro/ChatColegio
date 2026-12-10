package com.sistemasdistribuidos.chatcolegio.messaging;

import com.sistemasdistribuidos.chatcolegio.dto.SendMessageRequest;
import com.sistemasdistribuidos.chatcolegio.entity.Mensaje;

public interface ChatMessageDispatcher {

    /**
     * Despacha un mensaje de chat a través del bus configurado (RabbitMQ AMQP o local en memoria).
     */
    Mensaje dispatch(SendMessageRequest request);

    String getBrokerMode();
}
