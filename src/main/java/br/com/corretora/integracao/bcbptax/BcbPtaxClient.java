package br.com.corretora.integracao.bcbptax;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import br.com.corretora.integracao.excecao.IntegracaoExternaException;

@Component
public class BcbPtaxClient {

    private static final Logger log = LoggerFactory.getLogger(BcbPtaxClient.class);
    private static final String FONTE = "BCB-PTAX";
    private static final DateTimeFormatter FORMATO_DATA_BCB = DateTimeFormatter.ofPattern("MM-dd-yyyy");

    private final RestClient restClient;

    public BcbPtaxClient(RestClient.Builder construtor,
                         @Value("${bcbptax.url-base}") String urlBase,
                         @Value("${bcbptax.timeout-conexao}") Duration timeoutConexao,
                         @Value("${bcbptax.timeout-leitura}") Duration timeoutLeitura) {
        HttpClientSettings configuracao = HttpClientSettings.defaults()
                .withTimeouts(timeoutConexao, timeoutLeitura);
        ClientHttpRequestFactory fabrica = ClientHttpRequestFactoryBuilder.detect().build(configuracao);
        this.restClient = construtor.baseUrl(urlBase).requestFactory(fabrica).build();
    }

    public List<CotacaoDolarBcb> buscarCotacoesDoDia(LocalDate data) {
        String dataBcb = data.format(FORMATO_DATA_BCB);

        try {
            PtaxBcbResposta resposta = restClient.get()
                    .uri("/CotacaoDolarDia(dataCotacao=@dataCotacao)?@dataCotacao='{data}'&$format=json", dataBcb)
                    .retrieve()
                    .body(PtaxBcbResposta.class);

            List<CotacaoDolarBcb> cotacoes = List.of();
            if (resposta != null && resposta.value() != null) {
                cotacoes = resposta.value();
            }

            log.info("Fonte={} data={} resultado=SUCESSO registros={}", FONTE, data, cotacoes.size());
            return cotacoes;

        } catch (HttpClientErrorException e) {
            log.warn("Fonte={} data={} resultado=FALHA status={}", FONTE, data, e.getStatusCode().value());
            throw new IntegracaoExternaException(
                    "O Banco Central recusou a consulta (status " + e.getStatusCode().value() + ")");

        } catch (HttpServerErrorException e) {
            log.warn("Fonte={} data={} resultado=FALHA status={}", FONTE, data, e.getStatusCode().value());
            throw new IntegracaoExternaException(
                    "O Banco Central está com problema (status " + e.getStatusCode().value() + ")");

        } catch (ResourceAccessException e) {
            log.warn("Fonte={} data={} resultado=FALHA motivo=indisponivel", FONTE, data);
            throw new IntegracaoExternaException("O Banco Central está indisponível no momento");
        }
    }
}
