package com.sistemasdistribuidos.chatcolegio.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sistemasdistribuidos.chatcolegio.entity.Conversation;
import com.sistemasdistribuidos.chatcolegio.entity.Mensaje;
import com.sistemasdistribuidos.chatcolegio.entity.Usuario;
import com.sistemasdistribuidos.chatcolegio.repository.ConversationRepository;
import com.sistemasdistribuidos.chatcolegio.repository.MensajeRepository;
import com.sistemasdistribuidos.chatcolegio.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final MensajeRepository mensajeRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<Conversation> listarConversacionesDelUsuario(Long usuarioId) {
        List<Conversation> conversaciones = conversationRepository
                .findByParticipante1IdOrParticipante2IdOrderByUpdateAtDesc(usuarioId, usuarioId);

        for (Conversation conv : conversaciones) {
            int noLeidos = mensajeRepository.countMensajesNoLeidos(conv.getId(), usuarioId);
            conv.setUnreadCount(noLeidos);

            List<Mensaje> ultimosMensajes = mensajeRepository
                    .findByHiloIdOrderByCreatedAtDesc(conv.getId(), PageRequest.of(0, 1));
            if (!ultimosMensajes.isEmpty()) {
                conv.setLastMessage(ultimosMensajes.get(0));
            }
        }
        return conversaciones;
    }

    @Transactional
    public Conversation obtenerOCrearConversacionDirecta(Long remitenteId, Long destinatarioId) {
        if (remitenteId.equals(destinatarioId)) {
            throw new IllegalArgumentException("No se puede crear una conversación 1:1 consigo mismo.");
        }

        Optional<Conversation> existente = conversationRepository
                .findConversacionDirecta(remitenteId, destinatarioId);
        if (existente.isPresent()) {
            return existente.get();
        }

        Usuario participante1 = usuarioRepository.findById(remitenteId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario remitente no encontrado: " + remitenteId));
        Usuario participante2 = usuarioRepository.findById(destinatarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario destinatario no encontrado: " + destinatarioId));

        Conversation nueva = new Conversation();
        nueva.setParticipante1(participante1);
        nueva.setParticipante2(participante2);
        nueva.setUpdateAt(LocalDateTime.now());
        return conversationRepository.save(nueva);
    }

    @Transactional(readOnly = true)
    public Optional<Conversation> buscarPorId(String id) {
        return conversationRepository.findById(id);
    }
}
