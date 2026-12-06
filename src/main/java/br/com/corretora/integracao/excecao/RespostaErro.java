package br.com.corretora.integracao.excecao;

import java.time.LocalDateTime;

public record RespostaErro(int status, String erro, LocalDateTime data) {
}
