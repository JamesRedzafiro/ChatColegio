package com.sistemasdistribuidos.chatcolegio.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sistemasdistribuidos.chatcolegio.dto.HistorialMensajesResponse;
import com.sistemasdistribuidos.chatcolegio.dto.SendMessageRequest;
import com.sistemasdistribuidos.chatcolegio.entity.Conversation;
import com.sistemasdistribuidos.chatcolegio.entity.Mensaje;
import com.sistemasdistribuidos.chatcolegio.entity.MessageStatus;
import com.sistemasdistribuidos.chatcolegio.entity.Usuario;
import com.sistemasdistribuidos.chatcolegio.repository.ConversationRepository;
import com.sistemasdistribuidos.chatcolegio.repository.MensajeRepository;
import com.sistemasdistribuidos.chatcolegio.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MensajeService {

    private final MensajeRepository mensajeRepository;
    private final ConversationRepository conversationRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public HistorialMensajesResponse obtenerHistorialPaginado(String hiloId, String cursor, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 100));
        Pageable limiteRegistros = PageRequest.of(0, safeLimit);
        List<Mensaje> raw;

        if (cursor == null || cursor.isBlank()) {
            raw = mensajeRepository.findByHiloIdOrderByCreatedAtDesc(hiloId, limiteRegistros);
        } else {
            LocalDateTime fechaCursor = LocalDateTime.parse(cursor, DateTimeFormatter.ISO_DATE_TIME);
            raw = mensajeRepository.findByHiloIdAndCreatedAtBeforeOrderByCreatedAtDesc(
                    hiloId, fechaCursor, limiteRegistros);
        }

        List<Mensaje> mensajes = new ArrayList<>(raw);
        String siguienteCursor = null;
        if (!mensajes.isEmpty() && mensajes.size() == safeLimit) {
            Mensaje ultimo = mensajes.get(mensajes.size() - 1);
            siguienteCursor = ultimo.getCreatedAt().format(DateTimeFormatter.ISO_DATE_TIME);
        }

        Collections.reverse(mensajes);

        return HistorialMensajesResponse.builder()
                .items(mensajes)
                .nextCursor(siguienteCursor)
                .build();
    }

    /**
     * Persiste un mensaje de forma idempotente usando clientMessageId para tolerar
     * reintentos de red o reentregas de colas AMQP (RabbitMQ).
     */
    @Transactional
    public Mensaje persistirMensajeDistribuido(SendMessageRequest request) {
        if (request.getClientMessageId() != null && !request.getClientMessageId().isBlank()) {
            Optional<Mensaje> duplicado = mensajeRepository.findByClientMessageId(request.getClientMessageId());
            if (duplicado.isPresent()) {
                return duplicado.get();
            }
        }

        Conversation hilo = conversationRepository.findById(request.getConversationId())
                .orElseThrow(() -> new IllegalArgumentException("Conversación no encontrada: " + request.getConversationId()));
        Usuario remitente = usuarioRepository.findById(request.getSenderId())
                .orElseThrow(() -> new IllegalArgumentException("Usuario remitente no encontrado: " + request.getSenderId()));

        LocalDateTime ahora = LocalDateTime.now();
        Mensaje mensaje = new Mensaje();
        mensaje.setClientMessageId(request.getClientMessageId());
        mensaje.setHilo(hilo);
        mensaje.setRemitente(remitente);
        mensaje.setContenido(request.getContent().trim());
        mensaje.setCreatedAt(ahora);
        mensaje.setStatus(MessageStatus.DELIVERED);

        Mensaje guardado = mensajeRepository.save(mensaje);
        hilo.setUpdateAt(ahora);
        conversationRepository.save(hilo);
        return guardado;
    }

    @Transactional
    public int marcarConversacionComoLeida(String hiloId, Long usuarioId) {
        return mensajeRepository.marcarComoLeidos(hiloId, usuarioId);
    }
}
