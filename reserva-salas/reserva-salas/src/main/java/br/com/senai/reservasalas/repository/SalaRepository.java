package br.com.senai.reservasalas.repository;

import br.com.senai.reservasalas.entity.Sala;
import org.springframework.data.jpa.repository.JpaRepository;

// save, findById, findAll... já vêm prontos do JpaRepository
public interface SalaRepository extends JpaRepository<Sala, Long> {
}
