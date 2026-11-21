package br.umc.caronas.service;

import br.umc.caronas.dto.VeiculoForm;
import br.umc.caronas.exception.RegraNegocioException;
import br.umc.caronas.model.Usuario;
import br.umc.caronas.model.Veiculo;
import br.umc.caronas.repository.CaronaRepository;
import br.umc.caronas.repository.VeiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class VeiculoService {

    private final VeiculoRepository veiculos;
    private final CaronaRepository caronas;

    public VeiculoService(VeiculoRepository veiculos, CaronaRepository caronas) {
        this.veiculos = veiculos;
        this.caronas = caronas;
    }

    @Transactional(readOnly = true)
    public List<Veiculo> listarDo(Usuario proprietario) {
        return veiculos.findByProprietarioOrderByModeloAsc(proprietario);
    }

    @Transactional(readOnly = true)
    public Veiculo buscarDoProprietario(Long id, Usuario proprietario) {
        Veiculo veiculo = veiculos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Veículo não encontrado"));
        if (!veiculo.getProprietario().getId().equals(proprietario.getId())) {
            throw new ResponseStatusException(FORBIDDEN, "Você não pode alterar o veículo de outra pessoa");
        }
        return veiculo;
    }

    @Transactional
    public Veiculo cadastrar(VeiculoForm form, Usuario proprietario) {
        String placa = normalizarPlaca(form.getPlaca());
        if (veiculos.existsByPlaca(placa)) {
            throw new RegraNegocioException("Já existe um veículo com essa placa");
        }
        Veiculo veiculo = new Veiculo();
        preencher(veiculo, form, placa);
        veiculo.setProprietario(proprietario);
        return veiculos.save(veiculo);
    }

    @Transactional
    public void atualizar(Long id, VeiculoForm form, Usuario proprietario) {
        Veiculo veiculo = buscarDoProprietario(id, proprietario);
        String placa = normalizarPlaca(form.getPlaca());
        if (veiculos.existsByPlacaAndIdNot(placa, id)) {
            throw new RegraNegocioException("Já existe um veículo com essa placa");
        }
        preencher(veiculo, form, placa);
        veiculos.save(veiculo);
    }

    @Transactional
    public void excluir(Long id, Usuario proprietario) {
        Veiculo veiculo = buscarDoProprietario(id, proprietario);
        if (caronas.existsByVeiculo(veiculo)) {
            throw new RegraNegocioException("Este veículo já foi usado em caronas e não pode ser excluído");
        }
        veiculos.delete(veiculo);
    }

    public VeiculoForm paraFormulario(Veiculo veiculo) {
        VeiculoForm form = new VeiculoForm();
        form.setModelo(veiculo.getModelo());
        form.setCor(veiculo.getCor());
        form.setPlaca(veiculo.getPlacaFormatada());
        return form;
    }

    private void preencher(Veiculo veiculo, VeiculoForm form, String placa) {
        veiculo.setModelo(form.getModelo().trim());
        veiculo.setCor(form.getCor().trim());
        veiculo.setPlaca(placa);
    }

    static String normalizarPlaca(String placa) {
        return placa.replace("-", "").trim().toUpperCase();
    }
}
