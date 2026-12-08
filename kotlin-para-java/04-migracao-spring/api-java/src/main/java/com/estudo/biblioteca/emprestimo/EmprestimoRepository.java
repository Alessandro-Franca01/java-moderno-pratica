package com.estudo.biblioteca.emprestimo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    @Query("select e from Emprestimo e join fetch e.livro where e.dataDevolucao is null and e.dataPrevista < :hoje order by e.dataPrevista")
    List<Emprestimo> atrasados(LocalDate hoje);
}
