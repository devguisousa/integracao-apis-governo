package br.com.corretora.integracao.bcbsgs;

public enum IndiceEconomico {

    IPCA(433),
    IGPM(189),
    SELIC(432);

    private final int codigoSerie;

    IndiceEconomico(int codigoSerie) {
        this.codigoSerie = codigoSerie;
    }

    public int getCodigoSerie() {
        return codigoSerie;
    }
}
