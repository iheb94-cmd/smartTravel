package com.example.SmartTravel.repository;

import com.example.SmartTravel.entity.Offre;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.example.SmartTravel.enums.StatutOffre;

import java.util.List;
import java.util.Optional;

@Repository
public interface OffreRepository extends JpaRepository<Offre, Long> {

    @EntityGraph(attributePaths = {"vol", "hotel", "circuit", "agent"})
    List<Offre> findByAgent_Email(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"vol", "hotel", "circuit", "agent"})
    @Query("select o from Offre o where o.idOffre = :id")
    Optional<Offre> findByIdForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = {"vol", "hotel", "circuit"})
    List<Offre> findByStatutAndNombrePlacesGreaterThan(
            StatutOffre statut,
            Integer nombrePlaces
    );

}
