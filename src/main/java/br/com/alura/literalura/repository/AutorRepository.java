package br.com.alura.literalura.repository;

import br.com.alura.literalura.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AutorRepository extends JpaRepository<Autor, Long> {

    Optional<Autor> findByNome(String nome);

    @Query("SELECT a FROM Autor a LEFT JOIN FETCH a.livros WHERE (a.anoFalecimento IS NULL OR a.anoFalecimento > :ano) AND a.anoNascimento <= :ano")
    List<Autor> findAutoresVivosEmAnoComLivros(@Param("ano")int ano);

    @Query("SELECT a FROM Autor a LEFT JOIN FETCH a.livros")
    List<Autor> findAllComLivros();

}
