package br.com.corretora.integracao.bcbptax;

import java.math.BigDecimal;

public record CotacaoDolarBcb(BigDecimal cotacaoCompra, BigDecimal cotacaoVenda) {
}
