package br.umc.caronas.catalogo;

import java.util.List;

public final class CoresVeiculo {

    public static final List<String> LISTA = List.of(
            "Branco",
            "Preto",
            "Prata",
            "Cinza",
            "Vermelho",
            "Azul",
            "Verde",
            "Amarelo",
            "Bege",
            "Marrom",
            "Laranja",
            "Vinho",
            "Dourado",
            "Rosa"
    );

    private CoresVeiculo() {
    }

    public static boolean contem(String cor) {
        if (cor == null) {
            return false;
        }
        return LISTA.contains(cor.trim());
    }
}
