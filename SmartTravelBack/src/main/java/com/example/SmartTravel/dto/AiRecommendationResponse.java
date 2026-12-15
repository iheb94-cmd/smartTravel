
package com.example.SmartTravel.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AiRecommendationResponse {

    private Long idOffre;
    private String nomOffre;
    private String destination;
    private String nomVol;
    private String nomHotel;
    private String nomCircuit;
    private BigDecimal prixTotal;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Integer nombrePlaces;
    private String raisonRecommandation;

    public Long getIdOffre() { return idOffre; }
    public void setIdOffre(Long idOffre) { this.idOffre = idOffre; }

    public String getNomOffre() { return nomOffre; }
    public void setNomOffre(String nomOffre) { this.nomOffre = nomOffre; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public String getNomVol() { return nomVol; }
    public void setNomVol(String nomVol) { this.nomVol = nomVol; }

    public String getNomHotel() { return nomHotel; }
    public void setNomHotel(String nomHotel) { this.nomHotel = nomHotel; }

    public String getNomCircuit() { return nomCircuit; }
    public void setNomCircuit(String nomCircuit) { this.nomCircuit = nomCircuit; }

    public BigDecimal getPrixTotal() { return prixTotal; }
    public void setPrixTotal(BigDecimal prixTotal) { this.prixTotal = prixTotal; }

    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }

    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }

    public Integer getNombrePlaces() { return nombrePlaces; }
    public void setNombrePlaces(Integer nombrePlaces) { this.nombrePlaces = nombrePlaces; }

    public String getRaisonRecommandation() {
        return raisonRecommandation;
    }

    public void setRaisonRecommandation(String raisonRecommandation) {
        this.raisonRecommandation = raisonRecommandation;
    }
}
