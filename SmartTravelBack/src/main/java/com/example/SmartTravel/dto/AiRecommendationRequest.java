
package com.example.SmartTravel.dto;

import java.math.BigDecimal;

public class AiRecommendationRequest {

    private BigDecimal budgetMax;
    private String destination;
    private String typeCircuit;
    private Integer nombreVoyageurs;

    public BigDecimal getBudgetMax() {
        return budgetMax;
    }

    public void setBudgetMax(BigDecimal budgetMax) {
        this.budgetMax = budgetMax;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public String getTypeCircuit() {
        return typeCircuit;
    }

    public void setTypeCircuit(String typeCircuit) {
        this.typeCircuit = typeCircuit;
    }

    public Integer getNombreVoyageurs() {
        return nombreVoyageurs;
    }

    public void setNombreVoyageurs(Integer nombreVoyageurs) {
        this.nombreVoyageurs = nombreVoyageurs;
    }
}
