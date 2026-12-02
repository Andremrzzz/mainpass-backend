package br.mainpass.acesso.solicitacao.dto;

/** Morador que vinculou o convidado (para o convidado escolher a quem pedir acesso). */
public record AnfitriaoResponse(Long id, String nome, String bloco, String unidade) {
}
