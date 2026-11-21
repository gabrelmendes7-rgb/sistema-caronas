package br.umc.caronas.repository;

import br.umc.caronas.model.Carona;
import br.umc.caronas.model.StatusCarona;
import br.umc.caronas.model.Usuario;
import br.umc.caronas.model.Veiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface CaronaRepository extends JpaRepository<Carona, Long> {

    // Consulta parametrizada (:status, :agora, :destino): o valor digitado nunca vira parte do SQL.
    @Query("""
            select c from Carona c
            where c.statusCarona = :status
              and c.dataHoraSaida > :agora
              and lower(c.destino) like lower(concat('%', :destino, '%'))
            order by c.dataHoraSaida asc
            """)
    List<Carona> buscarDisponiveis(@Param("status") StatusCarona status,
                                   @Param("agora") LocalDateTime agora,
                                   @Param("destino") String destino);

    List<Carona> findByMotoristaOrderByDataHoraSaidaDesc(Usuario motorista);

    boolean existsByVeiculo(Veiculo veiculo);
}
