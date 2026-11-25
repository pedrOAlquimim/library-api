package br.com.biblioteca.emprestimo;

import jakarta.validation.constraints.NotNull;

public record EmprestimoRequest(@NotNull Long livroId, @NotNull Long membroId) {}
