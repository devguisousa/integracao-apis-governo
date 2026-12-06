package br.com.corretora.integracao.bcbptax;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/integracoes/bcb/dolar")
public class BcbPtaxController {

    private final BcbPtaxService bcbPtaxService;

    public BcbPtaxController(BcbPtaxService bcbPtaxService) {
        this.bcbPtaxService = bcbPtaxService;
    }

    @GetMapping
    public CotacaoDolarResposta buscarCotacao(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return bcbPtaxService.buscarCotacao(data);
    }
}
