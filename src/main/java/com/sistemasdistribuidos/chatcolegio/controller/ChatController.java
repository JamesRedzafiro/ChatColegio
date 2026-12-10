package com.sistemasdistribuidos.chatcolegio.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sistemasdistribuidos.chatcolegio.dto.CrearConversacionRequest;
import com.sistemasdistribuidos.chatcolegio.dto.HistorialMensajesResponse;
import com.sistemasdistribuidos.chatcolegio.dto.SendMessageRequest;
import com.sistemasdistribuidos.chatcolegio.entity.Conversation;
import com.sistemasdistribuidos.chatcolegio.entity.Mensaje;
import com.sistemasdistribuidos.chatcolegio.messaging.ChatMessageDispatcher;
import com.sistemasdistribuidos.chatcolegio.service.ConversationService;
import com.sistemasdistribuidos.chatcolegio.service.MensajeService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/conversations")
@RequiredArgsConstructor
public class ChatController {

    private final ConversationService conversationService;
    private final MensajeService mensajeService;
    private final ChatMessageDispatcher messageDispatcher;

    @GetMapping
    public ResponseEntity<List<Conversation>> obtenerConversaciones(
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long usuarioId) {
        return ResponseEntity.ok(conversationService.listarConversacionesDelUsuario(usuarioId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Conversation> obtenerConversacionPorId(@PathVariable String id) {
        return conversationService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Conversation> obtenerOCrearConversacion(
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long usuarioId,
            @RequestBody CrearConversacionRequest request) {
        Long otroUsuarioId = Long.parseLong(request.getUserId());
        Conversation conversacion = conversationService.obtenerOCrearConversacionDirecta(usuarioId, otroUsuarioId);
        return ResponseEntity.ok(conversacion);
    }

    @GetMapping("/{id}/messages")
    public ResponseEntity<HistorialMensajesResponse> obtenerMensajesPaginados(
            @PathVariable String id,
            @RequestParam(required = false) String cursor,
            @RequestParam(defaultValue = "30") int limit) {
        return ResponseEntity.ok(mensajeService.obtenerHistorialPaginado(id, cursor, limit));
    }

    @PostMapping("/{id}/messages")
    public ResponseEntity<Map<String, Object>> enviarMensajeRest(
            @PathVariable String id,
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @Valid @RequestBody SendMessageRequest request) {
        request.setConversationId(id);
        if (request.getSenderId() == null && headerUserId != null) {
            request.setSenderId(headerUserId);
        }
        Mensaje dispatched = messageDispatcher.dispatch(request);
        return ResponseEntity.ok(Map.of(
                "brokerMode", messageDispatcher.getBrokerMode(),
                "dispatched", true,
                "messageId", dispatched != null ? dispatched.getId() : "QUEUED_AMQP"
        ));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<Map<String, Object>> marcarComoLeidos(
            @PathVariable String id,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long usuarioId) {
        int actualizados = mensajeService.marcarConversacionComoLeida(id, usuarioId);
        return ResponseEntity.ok(Map.of("conversationId", id, "markedAsRead", actualizados));
    }
}
