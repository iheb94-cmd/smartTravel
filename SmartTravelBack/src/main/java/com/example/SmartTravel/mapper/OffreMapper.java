package com.example.SmartTravel.mapper;

import com.example.SmartTravel.dto.OffreDto;
import com.example.SmartTravel.entity.Offre;

public class OffreMapper {

    public static OffreDto toDto(Offre offre) {

        OffreDto dto = new OffreDto();

        dto.setIdOffre(offre.getIdOffre());
        dto.setNomOffre(offre.getNomOffre());

        if (offre.getVol() != null) {
            dto.setVolId(offre.getVol().getIdVol());
            dto.setNomVol(
                    offre.getVol().getNumeroVol()
                            + " - "
                            + offre.getVol().getCompagnie()
            );
        }

        if (offre.getHotel() != null) {
            dto.setHotelId(offre.getHotel().getIdHotel());
            dto.setNomHotel(offre.getHotel().getNom());
        }

        if (offre.getCircuit() != null) {
            dto.setCircuitId(offre.getCircuit().getIdCircuit());
            dto.setNomCircuit(offre.getCircuit().getTitre());
        }

        dto.setPrixTotal(offre.getPrixTotal());
        dto.setDateDebut(offre.getDateDebut());
        dto.setDateFin(offre.getDateFin());
        dto.setNombrePlaces(offre.getNombrePlaces());
        dto.setStatut(offre.getStatut());

        if (offre.getAgent() != null) {
            dto.setAgentId(offre.getAgent().getId());
            dto.setAgentNom(
                    offre.getAgent().getPrenom()
                            + " "
                            + offre.getAgent().getNom()
            );
        }

        int placesVol = (offre.getVol() != null && offre.getVol().getNombrePlaces() != null)
                ? offre.getVol().getNombrePlaces() : Integer.MAX_VALUE;
        int placesOffre = offre.getNombrePlaces() != null ? offre.getNombrePlaces() : 0;
        dto.setPlacesDisponibles(Math.min(placesOffre, placesVol));

        int chambresHotel = (offre.getHotel() != null && offre.getHotel().getNombreChambres() != null)
                ? offre.getHotel().getNombreChambres() : 0;
        dto.setChambresDisponibles(chambresHotel);

        return dto;
    }
}
