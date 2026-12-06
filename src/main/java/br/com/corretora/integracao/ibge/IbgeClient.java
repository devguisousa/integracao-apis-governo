package br.com.corretora.integracao.ibge;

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
public class IbgeClient {

    private static final Logger log = LoggerFactory.getLogger(IbgeClient.class);
    private static final String FONTE = "IBGE";

    private final RestClient restClient;

    public IbgeClient(RestClient.Builder construtor,
                      @Value("${ibge.url-base}") String urlBase,
                      @Value("${ibge.timeout-conexao}") Duration timeoutConexao,
                      @Value("${ibge.timeout-leitura}") Duration timeoutLeitura) {
        HttpClientSettings configuracao = HttpClientSettings.defaults()
                .withTimeouts(timeoutConexao, timeoutLeitura);
        ClientHttpRequestFactory fabrica = ClientHttpRequestFactoryBuilder.detect().build(configuracao);
        this.restClient = construtor.baseUrl(urlBase).requestFactory(fabrica).build();
    }

    public List<MunicipioIbgeResposta> buscarMunicipiosPorUf(String uf) {
        try {
            MunicipioIbgeResposta[] municipios = restClient.get()
                    .uri("/estados/{uf}/municipios", uf)
                    .retrieve()
                    .body(MunicipioIbgeResposta[].class);

            if (municipios == null) {
                municipios = new MunicipioIbgeResposta[0];
            }

            log.info("Fonte={} consulta=municipios uf={} resultado=SUCESSO registros={}",
                    FONTE, uf, municipios.length);
            return List.of(municipios);

        } catch (HttpClientErrorException e) {
            log.warn("Fonte={} consulta=municipios uf={} resultado=FALHA status={}",
                    FONTE, uf, e.getStatusCode().value());
            throw new IntegracaoExternaException(
                    "O IBGE recusou a consulta (status " + e.getStatusCode().value() + ")");

        } catch (HttpServerErrorException e) {
            log.warn("Fonte={} consulta=municipios uf={} resultado=FALHA status={}",
                    FONTE, uf, e.getStatusCode().value());
            throw new IntegracaoExternaException(
                    "O IBGE está com problema (status " + e.getStatusCode().value() + ")");

        } catch (ResourceAccessException e) {
            log.warn("Fonte={} consulta=municipios uf={} resultado=FALHA motivo=indisponivel",
                    FONTE, uf);
            throw new IntegracaoExternaException("O IBGE está indisponível no momento");
        }
    }
}
