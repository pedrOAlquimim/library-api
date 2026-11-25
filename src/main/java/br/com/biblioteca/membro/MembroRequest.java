package br.com.biblioteca.membro;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MembroRequest(
    @NotBlank String nome, @NotBlank @Email String email, @NotNull TipoMembro tipo) {}
