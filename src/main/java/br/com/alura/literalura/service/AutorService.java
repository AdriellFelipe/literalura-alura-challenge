package br.com.alura.literalura.service;


import br.com.alura.literalura.model.Autor;
import br.com.alura.literalura.repository.AutorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AutorService {

    @Autowired
    private AutorRepository autorRepository;

    public List<Autor> listarAutores() {
        return autorRepository.findAllComLivros();
    }

    public List<Autor> listarAutoresVivosEmAno(int ano) {
        return autorRepository.findAutoresVivosEmAnoComLivros(ano);
    }

    public Autor criarAutor(Autor autor) {
        return autorRepository.save(autor);
    }

    public Optional<Autor> buscarAutorPorId(Long id) {
        return autorRepository.findById(id);
    }

    public Optional<Autor> buscarAutorPorNome(String nome) {
        return autorRepository.findByNome(nome);
    }

    public Autor atualizarAutor(Long id, Autor autorDetalhes) {
        Autor autor = autorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Autor não encontrado! "));
        autor.setNome(autorDetalhes.getNome());
        autor.setAnoNascimento(autorDetalhes.getAnoNascimento());
        autor.setAnoFalecimento(autorDetalhes.getAnoFalecimento());
        return autorRepository.save(autor);
    }

    public void excluirAutor(Long id) {
        autorRepository.deleteById(id);
    }
}
