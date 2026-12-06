package br.com.corretora.integracao.bcbptax;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.corretora.integracao.excecao.IntegracaoExternaException;
import br.com.corretora.integracao.excecao.RecursoNaoEncontradoException;
import br.com.corretora.integracao.excecao.RequisicaoInvalidaException;

@ExtendWith(MockitoExtension.class)
class BcbPtaxServiceTest {

    @Mock
    BcbPtaxClient bcbPtaxClient;

    @InjectMocks
    BcbPtaxService bcbPtaxService;

    private CotacaoDolarBcb criarCotacaoBcb() {
        return new CotacaoDolarBcb(new BigDecimal("5.69280"), new BigDecimal("5.69340"));
    }

    @Test
    void converteCotacaoDoBancoCentralParaONossoFormato() {
        LocalDate data = LocalDate.of(2026, 12, 4);
        when(bcbPtaxClient.buscarCotacoesDoDia(data)).thenReturn(List.of(criarCotacaoBcb()));

        CotacaoDolarResposta cotacao = bcbPtaxService.buscarCotacao(data);

        assertEquals(data, cotacao.data());
        assertEquals(new BigDecimal("5.69280"), cotacao.compra());
        assertEquals(new BigDecimal("5.69340"), cotacao.venda());
    }

    @Test
    void dataSemCotacaoLancaRecursoNaoEncontrado() {
        LocalDate sabado = LocalDate.of(2026, 12, 5);
        when(bcbPtaxClient.buscarCotacoesDoDia(sabado)).thenReturn(List.of());

        assertThrows(RecursoNaoEncontradoException.class, () -> bcbPtaxService.buscarCotacao(sabado));
    }

    @Test
    void dataFuturaNaoChamaOBancoCentral() {
        LocalDate amanha = LocalDate.now().plusDays(1);

        assertThrows(RequisicaoInvalidaException.class, () -> bcbPtaxService.buscarCotacao(amanha));

        verify(bcbPtaxClient, never()).buscarCotacoesDoDia(any(LocalDate.class));
    }

    @Test
    void semDataVoltaOsDiasAteEncontrarACotacao() {
        when(bcbPtaxClient.buscarCotacoesDoDia(any(LocalDate.class)))
                .thenReturn(List.of(), List.of(), List.of(criarCotacaoBcb()));

        CotacaoDolarResposta cotacao = bcbPtaxService.buscarCotacao(null);

        verify(bcbPtaxClient, times(3)).buscarCotacoesDoDia(any(LocalDate.class));
        assertEquals(LocalDate.now().minusDays(2), cotacao.data());
    }

    @Test
    void semDataELimitaABuscaEmSeteDias() {
        when(bcbPtaxClient.buscarCotacoesDoDia(any(LocalDate.class))).thenReturn(List.of());

        assertThrows(RecursoNaoEncontradoException.class, () -> bcbPtaxService.buscarCotacao(null));

        verify(bcbPtaxClient, times(7)).buscarCotacoesDoDia(any(LocalDate.class));
    }

    @Test
    void falhaDoBancoCentralEPropagadaParaOTratadorDeErros() {
        LocalDate data = LocalDate.of(2026, 12, 4);
        when(bcbPtaxClient.buscarCotacoesDoDia(data))
                .thenThrow(new IntegracaoExternaException("O Banco Central está indisponível no momento"));

        assertThrows(IntegracaoExternaException.class, () -> bcbPtaxService.buscarCotacao(data));
    }
}
