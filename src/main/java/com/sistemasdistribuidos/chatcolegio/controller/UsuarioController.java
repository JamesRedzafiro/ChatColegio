package com.sistemasdistribuidos.chatcolegio.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sistemasdistribuidos.chatcolegio.dto.UserDto;
import com.sistemasdistribuidos.chatcolegio.entity.Usuario;
import com.sistemasdistribuidos.chatcolegio.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;

    @GetMapping
    public ResponseEntity<List<UserDto>> buscarUsuarios(@RequestParam(value = "search", defaultValue = "") String query) {
        List<Usuario> usuarios = query.isBlank()
                ? usuarioRepository.findAll()
                : usuarioRepository.findByNombresContainingIgnoreCaseOrApellidosContainingIgnoreCase(query.trim(), query.trim());

        List<UserDto> resultados = usuarios.stream()
                .map(u -> new UserDto(String.valueOf(u.getId()), u.getNombreCompleto(), u.getAvatarUrl()))
                .toList();
        return ResponseEntity.ok(resultados);
    }
}
