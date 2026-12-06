package br.com.corretora.integracao.excecao;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class TratadorDeErros {

    private static final Logger log = LoggerFactory.getLogger(TratadorDeErros.class);

    @ExceptionHandler(IntegracaoExternaException.class)
    public ResponseEntity<RespostaErro> integracaoExterna(IntegracaoExternaException e) {
        log.warn("Falha na fonte externa: {}", e.getMessage());
        return resposta(HttpStatus.BAD_GATEWAY, e.getMessage());
    }

    @ExceptionHandler(RequisicaoInvalidaException.class)
    public ResponseEntity<RespostaErro> requisicaoInvalida(RequisicaoInvalidaException e) {
        return resposta(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<RespostaErro> parametroComTipoInvalido(MethodArgumentTypeMismatchException e) {
        return resposta(HttpStatus.BAD_REQUEST, "Valor inválido para o parâmetro " + e.getName());
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<RespostaErro> recursoNaoEncontrado(RecursoNaoEncontradoException e) {
        return resposta(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<RespostaErro> rotaInexistente(NoResourceFoundException e) {
        return resposta(HttpStatus.NOT_FOUND, "Rota não encontrada: /" + e.getResourcePath());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<RespostaErro> erroInterno(Exception e) {
        log.error("Erro interno não tratado", e);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno do servidor");
    }

    private ResponseEntity<RespostaErro> resposta(HttpStatus status, String mensagem) {
        RespostaErro corpo = new RespostaErro(status.value(), mensagem, LocalDateTime.now());
        return ResponseEntity.status(status).body(corpo);
    }
}
