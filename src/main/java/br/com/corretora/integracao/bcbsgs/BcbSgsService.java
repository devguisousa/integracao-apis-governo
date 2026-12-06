package br.com.corretora.integracao.bcbsgs;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import br.com.corretora.integracao.excecao.IntegracaoExternaException;
import br.com.corretora.integracao.excecao.RecursoNaoEncontradoException;
import br.com.corretora.integracao.excecao.RequisicaoInvalidaException;

@Service
public class BcbSgsService {

    private static final int QUANTIDADE_MAXIMA = 20;
    private static final DateTimeFormatter FORMATO_DATA_BCB = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final BcbSgsClient bcbSgsClient;

    public BcbSgsService(BcbSgsClient bcbSgsClient) {
        this.bcbSgsClient = bcbSgsClient;
    }

    public List<IndiceResposta> listarUltimosValores(String nomeIndice, int quantidade) {
        IndiceEconomico indice = buscarIndice(nomeIndice);
        validarQuantidade(quantidade);

        List<ValorSerieBcbResposta> valoresBcb = bcbSgsClient.buscarUltimosValores(indice.getCodigoSerie(), quantidade);

        if (valoresBcb.isEmpty()) {
            throw new RecursoNaoEncontradoException("Nenhum valor encontrado para o índice " + indice);
        }

        return converterValores(valoresBcb, indice);
    }

    private IndiceEconomico buscarIndice(String nomeIndice) {
        if (nomeIndice != null) {
            for (IndiceEconomico indice : IndiceEconomico.values()) {
                if (indice.name().equalsIgnoreCase(nomeIndice.trim())) {
                    return indice;
                }
            }
        }
        throw new RequisicaoInvalidaException("Índice inválido. Use: IPCA, IGPM ou SELIC");
    }

    private void validarQuantidade(int quantidade) {
        if (quantidade < 1 || quantidade > QUANTIDADE_MAXIMA) {
            throw new RequisicaoInvalidaException("A quantidade deve ficar entre 1 e " + QUANTIDADE_MAXIMA);
        }
    }

    private List<IndiceResposta> converterValores(List<ValorSerieBcbResposta> valoresBcb, IndiceEconomico indice) {
        List<IndiceResposta> valores = new ArrayList<>();
        for (ValorSerieBcbResposta valorBcb : valoresBcb) {
            valores.add(converterValor(valorBcb, indice));
        }
        return valores;
    }

    private IndiceResposta converterValor(ValorSerieBcbResposta valorBcb, IndiceEconomico indice) {
        if (valorBcb.data() == null || valorBcb.valor() == null) {
            throw new IntegracaoExternaException("O Banco Central devolveu dados em formato inesperado");
        }

        try {
            LocalDate data = LocalDate.parse(valorBcb.data(), FORMATO_DATA_BCB);
            BigDecimal valor = new BigDecimal(valorBcb.valor());
            return new IndiceResposta(indice.name(), data, valor);
        } catch (DateTimeParseException | NumberFormatException e) {
            throw new IntegracaoExternaException("O Banco Central devolveu dados em formato inesperado");
        }
    }
}
