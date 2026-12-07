package br.com.bancoalimentos.service;

import br.com.bancoalimentos.domain.Alimento;
import br.com.bancoalimentos.domain.Categoria;
import br.com.bancoalimentos.domain.RegraNegocioException;
import br.com.bancoalimentos.domain.Unidade;
import br.com.bancoalimentos.repository.AlimentoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Mantem o catalogo de alimentos aceitos pelo banco. */
@Service
public class AlimentoService {

    private final AlimentoRepository alimentoRepository;

    public AlimentoService(AlimentoRepository alimentoRepository) {
        this.alimentoRepository = alimentoRepository;
    }

    public List<Alimento> listar() {
        return alimentoRepository.findAll();
    }

    @Transactional
    public Alimento cadastrar(String nome, Categoria categoria, Unidade unidade) {
        if (nome == null || nome.isBlank()) {
            throw new RegraNegocioException("Informe o nome do alimento.");
        }
        if (categoria == null || unidade == null) {
            throw new RegraNegocioException("Informe categoria e unidade do alimento.");
        }
        return alimentoRepository.save(new Alimento(nome.trim(), categoria, unidade));
    }
}
