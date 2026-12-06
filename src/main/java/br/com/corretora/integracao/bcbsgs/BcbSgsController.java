package br.com.corretora.integracao.bcbsgs;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/integracoes/bcb/indices")
public class BcbSgsController {

    private final BcbSgsService bcbSgsService;

    public BcbSgsController(BcbSgsService bcbSgsService) {
        this.bcbSgsService = bcbSgsService;
    }

    @GetMapping("/{indice}")
    public List<IndiceResposta> listarUltimosValores(@PathVariable String indice,
                                                     @RequestParam(defaultValue = "12") int quantidade) {
        return bcbSgsService.listarUltimosValores(indice, quantidade);
    }
}
