package br.com.biblioteca.membro;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record MembroUpdateRequest(@NotBlank String nome, @NotBlank @Email String email) {}
