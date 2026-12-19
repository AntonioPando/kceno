package com.kceno.usuario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PreferenciaAlimentariaRepository extends JpaRepository<PreferenciaAlimentaria, Long> {

    List<PreferenciaAlimentaria> findByUsuarioId(Long usuarioId);
}
