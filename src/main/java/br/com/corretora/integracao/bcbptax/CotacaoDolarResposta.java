package br.com.corretora.integracao.bcbptax;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CotacaoDolarResposta(LocalDate data, BigDecimal compra, BigDecimal venda) {
}
