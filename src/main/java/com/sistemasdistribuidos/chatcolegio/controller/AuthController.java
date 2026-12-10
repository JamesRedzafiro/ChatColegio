package com.sistemasdistribuidos.chatcolegio.controller;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sistemasdistribuidos.chatcolegio.dto.AuthResponse;
import com.sistemasdistribuidos.chatcolegio.dto.LoginRequest;
import com.sistemasdistribuidos.chatcolegio.dto.RefreshRequest;
import com.sistemasdistribuidos.chatcolegio.dto.UserDto;
import com.sistemasdistribuidos.chatcolegio.entity.EstadoUsuario;
import com.sistemasdistribuidos.chatcolegio.entity.Usuario;
import com.sistemasdistribuidos.chatcolegio.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final Map<String, Long> activeTokens = new ConcurrentHashMap<>();

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        if (request == null || request.getEmail() == null || request.getPassword() == null) {
            return ResponseEntity.badRequest().build();
        }

        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(request.getEmail().trim())
                .orElse(null);

        if (usuario == null || !matchesPassword(request.getPassword(), usuario.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        usuario.setStatus(EstadoUsuario.online);
        usuario.setLastSeenAt(LocalDateTime.now());
        usuarioRepository.save(usuario);

        String accessToken = "chat-" + UUID.randomUUID();
        String refreshToken = "refresh-" + UUID.randomUUID();
        activeTokens.put(accessToken, usuario.getId());
        activeTokens.put(refreshToken, usuario.getId());

        return ResponseEntity.ok(AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(3600)
                .user(toDto(usuario))
                .build());
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshRequest request) {
        if (request == null || request.getRefreshToken() == null || !activeTokens.containsKey(request.getRefreshToken())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Long userId = activeTokens.get(request.getRefreshToken());
        Usuario usuario = usuarioRepository.findById(userId).orElse(null);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String newAccess = "chat-" + UUID.randomUUID();
        activeTokens.put(newAccess, userId);

        return ResponseEntity.ok(AuthResponse.builder()
                .accessToken(newAccess)
                .refreshToken(request.getRefreshToken())
                .expiresIn(3600)
                .user(toDto(usuario))
                .build());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7).trim();
            Long userId = activeTokens.remove(token);
            if (userId != null) {
                usuarioRepository.findById(userId).ifPresent(u -> {
                    u.setStatus(EstadoUsuario.offline);
                    u.setLastSeenAt(LocalDateTime.now());
                    usuarioRepository.save(u);
                });
            }
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/demo-users")
    public ResponseEntity<List<Map<String, Object>>> listarUsuariosDemo() {
        List<Map<String, Object>> list = usuarioRepository.findAll().stream()
                .map(u -> Map.<String, Object>of(
                        "id", u.getId(),
                        "email", u.getEmail(),
                        "displayName", u.getNombreCompleto(),
                        "rol", u.getRol().name(),
                        "status", u.getStatus().name()
                ))
                .toList();
        return ResponseEntity.ok(list);
    }

    private UserDto toDto(Usuario u) {
        return new UserDto(String.valueOf(u.getId()), u.getNombreCompleto(), u.getAvatarUrl());
    }

    public static String sha256(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(md.digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private boolean matchesPassword(String raw, String storedHash) {
        if (storedHash == null) return false;
        return storedHash.equals(sha256(raw)) || storedHash.equals(raw);
    }
}
