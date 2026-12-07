package br.com.bancoalimentos.repository;

import br.com.bancoalimentos.domain.Doacao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoacaoRepository extends JpaRepository<Doacao, Long> {
}
