package com.devsenior.salon.usuarios.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import com.devsenior.salon.usuarios.model.Usuario;

import java.util.Optional;
import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByEmailIgnoreCase(String email);
    boolean existsByRol(com.devsenior.salon.usuarios.model.RolUsuario rol);
    java.util.Optional<Usuario> findByEmailIgnoreCase(String email);
    Optional<Usuario> findByIdAndSalonId(Long id, Long salonId);
    List<Usuario> findAllBySalonId(Long salonId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM Usuario u WHERE u.id = :id")
    Optional<Usuario> findByIdForUpdate(@Param("id") Long id);

}
