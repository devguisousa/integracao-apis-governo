package br.com.corretora.integracao.excecao;

public class IntegracaoExternaException extends RuntimeException {

    public IntegracaoExternaException(String mensagem) {
        super(mensagem);
    }
}
