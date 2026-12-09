package br.com.fiap.alertaapi.infra.handler.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record MethodArgumentNotValidResponseDTO(

        @Schema(example = "destinatario")
        String campo,

        @Schema(example = "O destinatário é obrigatório!")
        String mensagem

) {}