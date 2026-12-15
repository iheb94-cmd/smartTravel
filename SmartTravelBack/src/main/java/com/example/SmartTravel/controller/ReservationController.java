package com.example.SmartTravel.controller;

<<<<<<< HEAD
import com.example.SmartTravel.dto.AnnulationPreviewDto;
=======
>>>>>>> origin/main
import com.example.SmartTravel.dto.ReservationResponse;
import com.example.SmartTravel.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
<<<<<<< HEAD
import org.springframework.web.bind.annotation.*;
=======
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
>>>>>>> origin/main

import java.util.List;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @GetMapping("/me")
    public ResponseEntity<List<ReservationResponse>> getMyReservations(Authentication authentication) {
        return ResponseEntity.ok(reservationService.getUserReservations(authentication.getName()));
    }
<<<<<<< HEAD

    @GetMapping("/admin")
    public ResponseEntity<List<ReservationResponse>> getAll() {
        return ResponseEntity.ok(reservationService.getAllReservations());
    }

    @GetMapping("/{id}/annulation-preview")
    public ResponseEntity<AnnulationPreviewDto> getAnnulationPreview(
            @PathVariable("id") Long id,
            Authentication authentication) {
        return ResponseEntity.ok(reservationService.getAnnulationPreview(id, authentication.getName()));
    }

    @PostMapping("/{id}/annuler")
    public ResponseEntity<ReservationResponse> annulerReservation(
            @PathVariable("id") Long id,
            Authentication authentication) {
        return ResponseEntity.ok(reservationService.annulerReservation(id, authentication.getName()));
    }
=======
>>>>>>> origin/main
}
