package br.umc.caronas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class VeiculoForm {

    @NotBlank(message = "Informe o modelo")
    @Size(max = 60, message = "O modelo deve ter no máximo 60 caracteres")
    private String modelo;

    @NotBlank(message = "Informe a cor")
    @Size(max = 30, message = "A cor deve ter no máximo 30 caracteres")
    private String cor;

    @NotBlank(message = "Informe a placa")
    @Pattern(
            regexp = "[A-Za-z]{3}-?[0-9][A-Za-z0-9][0-9]{2}",
            message = "Placa inválida. Use o padrão antigo (ABC-1234) ou o Mercosul (ABC1D23)"
    )
    private String placa;

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getCor() {
        return cor;
    }

    public void setCor(String cor) {
        this.cor = cor;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }
}
