package br.edu.ifce.eventif.service;

import br.edu.ifce.eventif.dto.CategoriaFormDTO;
import br.edu.ifce.eventif.model.Categoria;
import br.edu.ifce.eventif.repository.CategoriaRepository;
import br.edu.ifce.eventif.repository.EventoRepository;
import br.edu.ifce.eventif.service.exception.RecursoNaoEncontradoException;
import br.edu.ifce.eventif.service.exception.RegraDeNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Camada de serviço para CRUD de Categorias pelo administrador (RF03 / RT01)
@Service
public class AdminCategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final EventoRepository eventoRepository;

    public AdminCategoriaService(CategoriaRepository categoriaRepository, EventoRepository eventoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.eventoRepository = eventoRepository;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listarTodas() {
        return categoriaRepository.findAllByOrderByNomeAsc();
    }

    @Transactional(readOnly = true)
    public CategoriaFormDTO prepararFormularioEdicao(Long categoriaId) {
        Categoria categoria = buscarPorId(categoriaId);
        return CategoriaFormDTO.fromEntity(categoria);
    }

    @Transactional
    public Categoria criar(CategoriaFormDTO dto) {
        String nome = dto.getNome().trim();
        if (categoriaRepository.findByNomeIgnoreCase(nome).isPresent()) {
            throw new RegraDeNegocioException("Já existe uma categoria cadastrada com o nome '" + nome + "'.");
        }
        return categoriaRepository.save(new Categoria(nome));
    }

    @Transactional
    public Categoria atualizar(Long categoriaId, CategoriaFormDTO dto) {
        Categoria categoria = buscarPorId(categoriaId);
        String nome = dto.getNome().trim();

        categoriaRepository.findByNomeIgnoreCase(nome)
                .filter(existente -> !existente.getId().equals(categoriaId))
                .ifPresent(existente -> {
                    throw new RegraDeNegocioException("Já existe outra categoria cadastrada com o nome '" + nome + "'.");
                });

        categoria.setNome(nome);
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public void excluir(Long categoriaId) {
        Categoria categoria = buscarPorId(categoriaId);

        if (eventoRepository.existsByCategoriaId(categoriaId)) {
            throw new RegraDeNegocioException(
                    "Não é possível excluir a categoria '" + categoria.getNome()
                            + "' pois existem eventos vinculados a ela."
            );
        }

        categoriaRepository.delete(categoria);
    }

    private Categoria buscarPorId(Long categoriaId) {
        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada."));
    }
}
