package br.com.corretora.integracao.ibge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
class IbgeServiceTest {

    @Mock
    IbgeClient ibgeClient;

    @InjectMocks
    IbgeService ibgeService;

    @Test
    void converteMunicipiosDoIbgeParaONossoFormato() {
        when(ibgeClient.buscarMunicipiosPorUf("SP")).thenReturn(List.of(
                new MunicipioIbgeResposta(3500105L, "Adamantina"),
                new MunicipioIbgeResposta(3550308L, "São Paulo")));

        List<MunicipioResposta> municipios = ibgeService.listarMunicipiosPorUf("SP");

        assertEquals(2, municipios.size());
        assertEquals(3500105L, municipios.get(0).codigoIbge());
        assertEquals("Adamantina", municipios.get(0).nome());
        assertEquals("SP", municipios.get(0).uf());
    }

    @Test
    void ufEmMinusculaEConsultadaEmMaiuscula() {
        when(ibgeClient.buscarMunicipiosPorUf("RJ")).thenReturn(List.of(
                new MunicipioIbgeResposta(3304557L, "Rio de Janeiro")));

        List<MunicipioResposta> municipios = ibgeService.listarMunicipiosPorUf(" rj ");

        verify(ibgeClient).buscarMunicipiosPorUf("RJ");
        assertEquals("RJ", municipios.get(0).uf());
    }

    @Test
    void ufComTamanhoInvalidoNaoChamaOIbge() {
        assertThrows(RequisicaoInvalidaException.class, () -> ibgeService.listarMunicipiosPorUf("SAO"));
        assertThrows(RequisicaoInvalidaException.class, () -> ibgeService.listarMunicipiosPorUf(null));

        verify(ibgeClient, never()).buscarMunicipiosPorUf(anyString());
    }

    @Test
    void ufInexistenteLancaRecursoNaoEncontrado() {
        when(ibgeClient.buscarMunicipiosPorUf("XX")).thenReturn(List.of());

        assertThrows(RecursoNaoEncontradoException.class, () -> ibgeService.listarMunicipiosPorUf("XX"));
    }

    @Test
    void falhaDoIbgeEPropagadaParaOTratadorDeErros() {
        when(ibgeClient.buscarMunicipiosPorUf("SP"))
                .thenThrow(new IntegracaoExternaException("O IBGE está indisponível no momento"));

        assertThrows(IntegracaoExternaException.class, () -> ibgeService.listarMunicipiosPorUf("SP"));
    }
}
