package br.com.library.livro;

public record LivroResponse(
    Long id, String titulo, String autor, String isbn, String categoria, int quantidadeExemplares) {

  public static LivroResponse de(Livro livro) {
    return new LivroResponse(
        livro.getId(),
        livro.getTitulo(),
        livro.getAutor(),
        livro.getIsbn(),
        livro.getCategoria(),
        livro.getQuantidadeExemplares());
  }
}
