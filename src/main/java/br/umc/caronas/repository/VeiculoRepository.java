package br.umc.caronas.repository;

import br.umc.caronas.model.Usuario;
import br.umc.caronas.model.Veiculo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {

    List<Veiculo> findByProprietarioOrderByModeloAsc(Usuario proprietario);

    boolean existsByPlaca(String placa);

    boolean existsByPlacaAndIdNot(String placa, Long id);
}
