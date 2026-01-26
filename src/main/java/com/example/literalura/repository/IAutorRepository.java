package com.example.literalura.repository;

import com.example.literalura.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface IAutorRepository extends JpaRepository<Autor, Integer> {
    Optional<Autor> findByNombre(String nombre);

    @Query("SELECT a FROM Autor a WHERE a.anioNacimiento <= :anioFin " +
            "AND (a.anioFallecimiento >= :anioInicio OR a.anioFallecimiento IS NULL)")
    List<Autor> findAutoresVivos(@Param("anioInicio")  Integer anioInicio,
                                 @Param("anioFin") Integer anioFin);
}


