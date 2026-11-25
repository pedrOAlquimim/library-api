package br.com.biblioteca.livro;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record LivroRequest(
    @NotBlank String titulo,
    @NotBlank String autor,
    @NotBlank @Pattern(regexp = "\\d{10}|\\d{13}") String isbn,
    @NotBlank String categoria,
    @NotNull @Min(1) Integer quantidadeExemplares) {}
