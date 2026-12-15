package com.example.SmartTravel.repository;

import com.example.SmartTravel.entity.Offre;
<<<<<<< HEAD
import com.example.SmartTravel.enums.StatutOffre;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
=======
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
>>>>>>> origin/main
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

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
<<<<<<< HEAD

    boolean existsByVol_IdVol(Long idVol);
    boolean existsByHotel_IdHotel(Long idHotel);
    boolean existsByCircuit_IdCircuit(Long idCircuit);

    // ---------- Propagation du statut (DISPONIBLE -> statut du composant) ----------

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Offre o SET o.statut = :statut WHERE o.vol.idVol = :id AND o.statut = com.example.SmartTravel.enums.StatutOffre.DISPONIBLE")
    int updateStatutByVol(@Param("id") Long id, @Param("statut") StatutOffre statut);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Offre o SET o.statut = :statut WHERE o.hotel.idHotel = :id AND o.statut = com.example.SmartTravel.enums.StatutOffre.DISPONIBLE")
    int updateStatutByHotel(@Param("id") Long id, @Param("statut") StatutOffre statut);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Offre o SET o.statut = :statut WHERE o.circuit.idCircuit = :id AND o.statut = com.example.SmartTravel.enums.StatutOffre.DISPONIBLE")
    int updateStatutByCircuit(@Param("id") Long id, @Param("statut") StatutOffre statut);

    // ---------- Plafonnement des places ----------

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Offre o SET o.nombrePlaces = :places WHERE o.vol.idVol = :id AND o.nombrePlaces > :places")
    int capPlacesByVol(@Param("id") Long id, @Param("places") Integer places);

    // ---------- 0 place => COMPLET ----------

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Offre o SET o.statut = com.example.SmartTravel.enums.StatutOffre.COMPLET " +
            "WHERE o.vol.idVol = :id AND o.nombrePlaces <= 0 " +
            "AND o.statut = com.example.SmartTravel.enums.StatutOffre.DISPONIBLE")
    int markCompletByVol(@Param("id") Long id);

    // ---------- Réouverture : COMPLET -> DISPONIBLE ----------
    // Condition : places > 0 ET vol, hôtel, circuit tous DISPONIBLE

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Offre o SET o.statut = com.example.SmartTravel.enums.StatutOffre.DISPONIBLE " +
            "WHERE o.vol.idVol = :id AND o.nombrePlaces > 0 " +
            "AND o.statut = com.example.SmartTravel.enums.StatutOffre.COMPLET " +
            "AND o.vol.idVol IN (SELECT v.idVol FROM Vol v WHERE v.statut = com.example.SmartTravel.enums.StatutOffre.DISPONIBLE) " +
            "AND o.hotel.idHotel IN (SELECT h.idHotel FROM Hotel h WHERE h.statut = com.example.SmartTravel.enums.StatutOffre.DISPONIBLE) " +
            "AND o.circuit.idCircuit IN (SELECT c.idCircuit FROM Circuit c WHERE c.statut = com.example.SmartTravel.enums.StatutOffre.DISPONIBLE)")
    int reopenByVol(@Param("id") Long id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Offre o SET o.statut = com.example.SmartTravel.enums.StatutOffre.DISPONIBLE " +
            "WHERE o.hotel.idHotel = :id AND o.nombrePlaces > 0 " +
            "AND o.statut = com.example.SmartTravel.enums.StatutOffre.COMPLET " +
            "AND o.vol.idVol IN (SELECT v.idVol FROM Vol v WHERE v.statut = com.example.SmartTravel.enums.StatutOffre.DISPONIBLE) " +
            "AND o.hotel.idHotel IN (SELECT h.idHotel FROM Hotel h WHERE h.statut = com.example.SmartTravel.enums.StatutOffre.DISPONIBLE) " +
            "AND o.circuit.idCircuit IN (SELECT c.idCircuit FROM Circuit c WHERE c.statut = com.example.SmartTravel.enums.StatutOffre.DISPONIBLE)")
    int reopenByHotel(@Param("id") Long id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Offre o SET o.statut = com.example.SmartTravel.enums.StatutOffre.DISPONIBLE " +
            "WHERE o.circuit.idCircuit = :id AND o.nombrePlaces > 0 " +
            "AND o.statut = com.example.SmartTravel.enums.StatutOffre.COMPLET " +
            "AND o.vol.idVol IN (SELECT v.idVol FROM Vol v WHERE v.statut = com.example.SmartTravel.enums.StatutOffre.DISPONIBLE) " +
            "AND o.hotel.idHotel IN (SELECT h.idHotel FROM Hotel h WHERE h.statut = com.example.SmartTravel.enums.StatutOffre.DISPONIBLE) " +
            "AND o.circuit.idCircuit IN (SELECT c.idCircuit FROM Circuit c WHERE c.statut = com.example.SmartTravel.enums.StatutOffre.DISPONIBLE)")
    int reopenByCircuit(@Param("id") Long id);
}
=======
}
>>>>>>> origin/main
