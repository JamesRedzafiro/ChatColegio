package com.sistemasdistribuidos.chatcolegio.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SendMessageRequest {

    @NotBlank
    private String conversationId;

    @NotNull
    private Long senderId;

    @NotBlank
    private String content;

    private String clientMessageId;
}
