package br.com.corretora.integracao.bcbsgs;

import java.time.Duration;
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
public class BcbSgsClient {

    private static final Logger log = LoggerFactory.getLogger(BcbSgsClient.class);
    private static final String FONTE = "BCB-SGS";

    private final RestClient restClient;

    public BcbSgsClient(RestClient.Builder construtor,
                        @Value("${bcbsgs.url-base}") String urlBase,
                        @Value("${bcbsgs.timeout-conexao}") Duration timeoutConexao,
                        @Value("${bcbsgs.timeout-leitura}") Duration timeoutLeitura) {
        HttpClientSettings configuracao = HttpClientSettings.defaults()
                .withTimeouts(timeoutConexao, timeoutLeitura);
        ClientHttpRequestFactory fabrica = ClientHttpRequestFactoryBuilder.detect().build(configuracao);
        this.restClient = construtor.baseUrl(urlBase).requestFactory(fabrica).build();
    }

    public List<ValorSerieBcbResposta> buscarUltimosValores(int codigoSerie, int quantidade) {
        try {
            ValorSerieBcbResposta[] valores = restClient.get()
                    .uri("/bcdata.sgs.{codigo}/dados/ultimos/{quantidade}?formato=json", codigoSerie, quantidade)
                    .retrieve()
                    .body(ValorSerieBcbResposta[].class);

            if (valores == null) {
                valores = new ValorSerieBcbResposta[0];
            }

            log.info("Fonte={} serie={} resultado=SUCESSO registros={}", FONTE, codigoSerie, valores.length);
            return List.of(valores);

        } catch (HttpClientErrorException e) {
            log.warn("Fonte={} serie={} resultado=FALHA status={}", FONTE, codigoSerie, e.getStatusCode().value());
            throw new IntegracaoExternaException(
                    "O Banco Central recusou a consulta (status " + e.getStatusCode().value() + ")");

        } catch (HttpServerErrorException e) {
            log.warn("Fonte={} serie={} resultado=FALHA status={}", FONTE, codigoSerie, e.getStatusCode().value());
            throw new IntegracaoExternaException(
                    "O Banco Central está com problema (status " + e.getStatusCode().value() + ")");

        } catch (ResourceAccessException e) {
            log.warn("Fonte={} serie={} resultado=FALHA motivo=indisponivel", FONTE, codigoSerie);
            throw new IntegracaoExternaException("O Banco Central está indisponível no momento");
        }
    }
}
