package br.com.library.book;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record BookRequest(
    @NotBlank String title,
    @NotBlank String author,
    @NotBlank @Pattern(regexp = "\\d{10}|\\d{13}") String isbn,
    @NotBlank String category,
    @NotNull @Min(1) Integer totalCopies) {}
