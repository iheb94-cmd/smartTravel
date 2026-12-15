
package com.example.SmartTravel.controller;

import com.example.SmartTravel.dto.AnnulationPreviewDto;
import com.example.SmartTravel.dto.ReservationResponse;
import com.example.SmartTravel.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @GetMapping("/me")
    public ResponseEntity<List<ReservationResponse>> getMyReservations(
            Authentication authentication) {
        return ResponseEntity.ok(
                reservationService.getUserReservations(authentication.getName())
        );
    }

    @GetMapping("/admin")
    public ResponseEntity<List<ReservationResponse>> getAll() {
        return ResponseEntity.ok(
                reservationService.getAllReservations()
        );
    }

    @GetMapping("/{id}/annulation-preview")
    public ResponseEntity<AnnulationPreviewDto> getAnnulationPreview(
            @PathVariable("id") Long id,
            Authentication authentication) {
        return ResponseEntity.ok(
                reservationService.getAnnulationPreview(id, authentication.getName())
        );
    }

    @PostMapping("/{id}/annuler")
    public ResponseEntity<ReservationResponse> annulerReservation(
            @PathVariable("id") Long id,
            Authentication authentication) {
        return ResponseEntity.ok(
                reservationService.annulerReservation(id, authentication.getName())
        );
    }
}
