package br.com.bancoalimentos.repository;

import br.com.bancoalimentos.domain.Alimento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlimentoRepository extends JpaRepository<Alimento, Long> {
}
