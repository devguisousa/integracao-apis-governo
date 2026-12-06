package br.com.corretora.integracao.ibge;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import br.com.corretora.integracao.excecao.RecursoNaoEncontradoException;
import br.com.corretora.integracao.excecao.RequisicaoInvalidaException;

@Service
public class IbgeService {

    private final IbgeClient ibgeClient;

    public IbgeService(IbgeClient ibgeClient) {
        this.ibgeClient = ibgeClient;
    }

    public List<MunicipioResposta> listarMunicipiosPorUf(String uf) {
        String ufNormalizada = normalizarUf(uf);

        List<MunicipioIbgeResposta> municipiosIbge = ibgeClient.buscarMunicipiosPorUf(ufNormalizada);

        if (municipiosIbge.isEmpty()) {
            throw new RecursoNaoEncontradoException("UF não encontrada: " + ufNormalizada);
        }

        return converterMunicipios(municipiosIbge, ufNormalizada);
    }

    private String normalizarUf(String uf) {
        if (uf == null || uf.trim().length() != 2) {
            throw new RequisicaoInvalidaException("A UF deve ter 2 letras, por exemplo: SP");
        }
        return uf.trim().toUpperCase();
    }

    private List<MunicipioResposta> converterMunicipios(List<MunicipioIbgeResposta> municipiosIbge, String uf) {
        List<MunicipioResposta> municipios = new ArrayList<>();
        for (MunicipioIbgeResposta municipioIbge : municipiosIbge) {
            municipios.add(new MunicipioResposta(municipioIbge.id(), municipioIbge.nome(), uf));
        }
        return municipios;
    }
}
