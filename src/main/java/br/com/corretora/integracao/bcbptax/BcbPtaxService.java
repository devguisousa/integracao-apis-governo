package br.com.corretora.integracao.bcbptax;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import br.com.corretora.integracao.excecao.RecursoNaoEncontradoException;
import br.com.corretora.integracao.excecao.RequisicaoInvalidaException;

@Service
public class BcbPtaxService {

    private static final int DIAS_PARA_VOLTAR = 7;

    private final BcbPtaxClient bcbPtaxClient;

    public BcbPtaxService(BcbPtaxClient bcbPtaxClient) {
        this.bcbPtaxClient = bcbPtaxClient;
    }

    public CotacaoDolarResposta buscarCotacao(LocalDate data) {
        if (data == null) {
            return buscarUltimaCotacao();
        }
        return buscarCotacaoDoDia(data);
    }

    private CotacaoDolarResposta buscarCotacaoDoDia(LocalDate data) {
        if (data.isAfter(LocalDate.now())) {
            throw new RequisicaoInvalidaException("A data não pode ser futura");
        }

        List<CotacaoDolarBcb> cotacoes = bcbPtaxClient.buscarCotacoesDoDia(data);

        if (cotacoes.isEmpty()) {
            throw new RecursoNaoEncontradoException(
                    "Sem cotação do dólar em " + data + " (fim de semana ou feriado)");
        }

        return converterCotacao(cotacoes.get(0), data);
    }

    private CotacaoDolarResposta buscarUltimaCotacao() {
        LocalDate data = LocalDate.now();

        for (int i = 0; i < DIAS_PARA_VOLTAR; i++) {
            List<CotacaoDolarBcb> cotacoes = bcbPtaxClient.buscarCotacoesDoDia(data);

            if (!cotacoes.isEmpty()) {
                return converterCotacao(cotacoes.get(0), data);
            }

            data = data.minusDays(1);
        }

        throw new RecursoNaoEncontradoException(
                "Nenhuma cotação do dólar encontrada nos últimos " + DIAS_PARA_VOLTAR + " dias");
    }

    private CotacaoDolarResposta converterCotacao(CotacaoDolarBcb cotacaoBcb, LocalDate data) {
        return new CotacaoDolarResposta(data, cotacaoBcb.cotacaoCompra(), cotacaoBcb.cotacaoVenda());
    }
}
