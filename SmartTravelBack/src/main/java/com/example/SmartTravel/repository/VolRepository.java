package com.example.SmartTravel.repository;

import com.example.SmartTravel.entity.Vol;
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
public interface VolRepository extends JpaRepository<Vol, Long> {

    @Query("""
            select v from Vol v
            where lower(v.numeroVol) like lower(concat('%', :q, '%'))
               or lower(v.villeDepart) like lower(concat('%', :q, '%'))
               or lower(v.villeArrivee) like lower(concat('%', :q, '%'))
               or lower(v.compagnie) like lower(concat('%', :q, '%'))
            order by v.dateDepart
            """)
    List<Vol> search(@Param("q") String q);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Vol v where v.idVol = :id")
    Optional<Vol> findByIdForUpdate(@Param("id") Long id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Vol v SET v.nombrePlaces = v.nombrePlaces - :q WHERE v.idVol = :id AND v.nombrePlaces >= :q")
    int decrementPlaces(@Param("id") Long id, @Param("q") Integer q);
}
