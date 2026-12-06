package br.com.corretora.integracao.bcbsgs;

import java.math.BigDecimal;
import java.time.LocalDate;

public record IndiceResposta(String indice, LocalDate data, BigDecimal valor) {
}
