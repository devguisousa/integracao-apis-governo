package br.com.corretora.integracao.ibge;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/integracoes/ibge")
public class IbgeController {

    private final IbgeService ibgeService;

    public IbgeController(IbgeService ibgeService) {
        this.ibgeService = ibgeService;
    }

    @GetMapping("/estados/{uf}/municipios")
    public List<MunicipioResposta> listarMunicipios(@PathVariable String uf) {
        return ibgeService.listarMunicipiosPorUf(uf);
    }
}
