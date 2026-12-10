package com.sistemasdistribuidos.chatcolegio.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.sistemasdistribuidos.chatcolegio.messaging.ChatMessageDispatcher;
import com.sistemasdistribuidos.chatcolegio.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ChatViewController {

    private final UsuarioRepository usuarioRepository;
    private final ChatMessageDispatcher dispatcher;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("usuarios", usuarioRepository.findAll());
        model.addAttribute("brokerMode", dispatcher.getBrokerMode());
        return "chat";
    }
}
