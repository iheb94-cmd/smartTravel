package com.example.SmartTravel.repository;

import com.example.SmartTravel.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUser_EmailOrderByCreatedAtDesc(String email);

    Optional<Reservation> findByPayment_Id(Long paymentId);
}
