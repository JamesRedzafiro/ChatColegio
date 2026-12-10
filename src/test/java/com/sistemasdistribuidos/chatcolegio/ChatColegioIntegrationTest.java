package com.sistemasdistribuidos.chatcolegio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.sistemasdistribuidos.chatcolegio.dto.SendMessageRequest;
import com.sistemasdistribuidos.chatcolegio.entity.Mensaje;
import com.sistemasdistribuidos.chatcolegio.service.MensajeService;

@SpringBootTest
class ChatColegioIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private MensajeService mensajeService;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void vistaPrincipalThymeleafResponde200() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
    }

    @Test
    void loginRealContraUsuariosSemillaFlyway() throws Exception {
        mvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"prof.james@colegio.edu.pe\",\"password\":\"demo123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isString())
                .andExpect(jsonPath("$.user.displayName").value("Prof. James Piñas"));

        mvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"prof.james@colegio.edu.pe\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void buscarUsuariosYListarConversacionesConNoLeidos() throws Exception {
        mvc.perform(get("/users").param("search", "Ana"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].displayName").value("Ana Torres"));

        mvc.perform(get("/conversations").header("X-User-Id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(2)));
    }

    @Test
    void persistenciaDistribuidaEsIdempotentePorClientMessageId() {
        SendMessageRequest req = new SendMessageRequest("conv-demo-001", 1L, "Mensaje idempotente", "idem-key-001");
        Mensaje primero = mensajeService.persistirMensajeDistribuido(req);
        Mensaje segundo = mensajeService.persistirMensajeDistribuido(req);
        assertThat(segundo.getId()).isEqualTo(primero.getId());
    }

    @Test
    void enviarMensajeYMarcarComoLeidoViaRest() throws Exception {
        mvc.perform(post("/conversations/conv-demo-001/messages")
                        .header("X-User-Id", "2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"conversationId\":\"conv-demo-001\",\"senderId\":2,\"content\":\"Hola en vivo\",\"clientMessageId\":\"rest-001\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dispatched").value(true));

        mvc.perform(get("/conversations/conv-demo-001/messages").param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray());

        mvc.perform(patch("/conversations/conv-demo-001/read").header("X-User-Id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversationId").value("conv-demo-001"));
    }
}
