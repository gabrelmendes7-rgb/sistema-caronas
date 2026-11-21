package br.umc.caronas.model;

/**
 * Regra de exclusividade da UMC: toda carona tem o campus como destino ou como origem.
 */
public enum SentidoCarona {
    PARA_UMC("Indo para a UMC"),
    SAINDO_DA_UMC("Saindo da UMC");

    private final String descricao;

    SentidoCarona(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
