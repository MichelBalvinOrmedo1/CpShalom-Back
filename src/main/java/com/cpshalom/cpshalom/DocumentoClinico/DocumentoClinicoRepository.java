package com.cpshalom.cpshalom.DocumentoClinico;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentoClinicoRepository extends JpaRepository<DocumentoClinico, UUID> {
    List<DocumentoClinico> findByHistoriaClinicaId(UUID idHistoria);
}

