package br.com.biblioteca.membro;

import java.math.BigDecimal;

public record MembroResponse(
    Long id,
    String nome,
    String email,
    TipoMembro tipo,
    int limiteEmprestimos,
    int prazoDias,
    BigDecimal multaPorDia) {

  public static MembroResponse de(Membro membro) {
    return new MembroResponse(
        membro.getId(),
        membro.getNome(),
        membro.getEmail(),
        membro.tipo(),
        membro.limiteEmprestimos(),
        membro.prazoDias(),
        membro.multaPorDia());
  }
}
