package br.com.corretora.integracao.bcbsgs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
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
class BcbSgsServiceTest {

    @Mock
    BcbSgsClient bcbSgsClient;

    @InjectMocks
    BcbSgsService bcbSgsService;

    @Test
    void converteValoresDoBancoCentralParaONossoFormato() {
        when(bcbSgsClient.buscarUltimosValores(433, 2)).thenReturn(List.of(
                new ValorSerieBcbResposta("01/09/2026", "0.82"),
                new ValorSerieBcbResposta("01/10/2026", "0.14")));

        List<IndiceResposta> valores = bcbSgsService.listarUltimosValores("IPCA", 2);

        assertEquals(2, valores.size());
        assertEquals("IPCA", valores.get(0).indice());
        assertEquals(LocalDate.of(2026, 9, 1), valores.get(0).data());
        assertEquals(new BigDecimal("0.82"), valores.get(0).valor());
    }

    @Test
    void nomeDoIndiceEmMinusculaUsaACodigoDaSerieCerta() {
        when(bcbSgsClient.buscarUltimosValores(189, 1)).thenReturn(List.of(
                new ValorSerieBcbResposta("01/11/2026", "1.24")));

        List<IndiceResposta> valores = bcbSgsService.listarUltimosValores("igpm", 1);

        verify(bcbSgsClient).buscarUltimosValores(189, 1);
        assertEquals("IGPM", valores.get(0).indice());
    }

    @Test
    void indiceInvalidoNaoChamaOBancoCentral() {
        assertThrows(RequisicaoInvalidaException.class, () -> bcbSgsService.listarUltimosValores("DOLAR", 5));
        assertThrows(RequisicaoInvalidaException.class, () -> bcbSgsService.listarUltimosValores(null, 5));

        verify(bcbSgsClient, never()).buscarUltimosValores(anyInt(), anyInt());
    }

    @Test
    void quantidadeForaDoLimiteNaoChamaOBancoCentral() {
        assertThrows(RequisicaoInvalidaException.class, () -> bcbSgsService.listarUltimosValores("IPCA", 0));
        assertThrows(RequisicaoInvalidaException.class, () -> bcbSgsService.listarUltimosValores("IPCA", 21));

        verify(bcbSgsClient, never()).buscarUltimosValores(anyInt(), anyInt());
    }

    @Test
    void listaVaziaDoBancoCentralLancaRecursoNaoEncontrado() {
        when(bcbSgsClient.buscarUltimosValores(432, 3)).thenReturn(List.of());

        assertThrows(RecursoNaoEncontradoException.class, () -> bcbSgsService.listarUltimosValores("SELIC", 3));
    }

    @Test
    void dadoEmFormatoInesperadoViraErroDaFonteExterna() {
        when(bcbSgsClient.buscarUltimosValores(433, 1)).thenReturn(List.of(
                new ValorSerieBcbResposta("2026-09-01", "abc")));

        assertThrows(IntegracaoExternaException.class, () -> bcbSgsService.listarUltimosValores("IPCA", 1));
    }

    @Test
    void falhaDoBancoCentralEPropagadaParaOTratadorDeErros() {
        when(bcbSgsClient.buscarUltimosValores(433, 5))
                .thenThrow(new IntegracaoExternaException("O Banco Central está indisponível no momento"));

        assertThrows(IntegracaoExternaException.class, () -> bcbSgsService.listarUltimosValores("IPCA", 5));
    }
}
