package com.example.SmartTravel.repository;

import com.example.SmartTravel.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
<<<<<<< HEAD
import org.springframework.data.jpa.repository.Query;
=======
>>>>>>> origin/main
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUser_EmailOrderByCreatedAtDesc(String email);

    Optional<Reservation> findByPayment_Id(Long paymentId);
<<<<<<< HEAD
    @Query("""
    SELECT r FROM Reservation r
    JOIN FETCH r.user
    JOIN FETCH r.offre
    JOIN FETCH r.payment
    ORDER BY r.createdAt DESC
""")
    List<Reservation> findAllWithDetails();
=======
>>>>>>> origin/main
}
