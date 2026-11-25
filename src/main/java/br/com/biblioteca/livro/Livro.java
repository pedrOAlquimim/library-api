package br.com.biblioteca.livro;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Livro {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String titulo;
  private String autor;

  @Column(unique = true)
  private String isbn;

  private String categoria;
  private int quantidadeExemplares;

  protected Livro() {}

  public Livro(
      String titulo, String autor, String isbn, String categoria, int quantidadeExemplares) {
    atualizar(titulo, autor, isbn, categoria, quantidadeExemplares);
  }

  public void atualizar(
      String titulo, String autor, String isbn, String categoria, int quantidadeExemplares) {
    this.titulo = titulo;
    this.autor = autor;
    this.isbn = isbn;
    this.categoria = categoria;
    this.quantidadeExemplares = quantidadeExemplares;
  }

  public void verificarDisponibilidade(long emprestimosAtivos) {
    if (emprestimosAtivos >= quantidadeExemplares) {
      throw new LivroIndisponivelException(titulo);
    }
  }

  public Long getId() {
    return id;
  }

  public String getTitulo() {
    return titulo;
  }

  public String getAutor() {
    return autor;
  }

  public String getIsbn() {
    return isbn;
  }

  public String getCategoria() {
    return categoria;
  }

  public int getQuantidadeExemplares() {
    return quantidadeExemplares;
  }
}
