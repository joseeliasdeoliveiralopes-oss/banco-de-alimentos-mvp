package br.com.bancoalimentos.repository;

import br.com.bancoalimentos.domain.Distribuicao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DistribuicaoRepository extends JpaRepository<Distribuicao, Long> {
}
