package com.example.SmartTravel.repository;

import com.example.SmartTravel.entity.Hotel;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long> {

    @Query("""
            SELECT h FROM Hotel h
            WHERE LOWER(h.nom) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(h.pays) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(h.ville) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(h.typeHebergement) LIKE LOWER(CONCAT('%', :q, '%'))
            ORDER BY h.nom
            """)
    List<Hotel> search(@Param("q") String q);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select h from Hotel h where h.idHotel = :id")
    Optional<Hotel> findByIdForUpdate(@Param("id") Long id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Hotel h SET h.nombreChambres = COALESCE(h.nombreChambres, 0) - :n WHERE h.idHotel = :id AND COALESCE(h.nombreChambres, 0) >= :n")
    int decrementChambres(@Param("id") Long id, @Param("n") Integer n);
}
