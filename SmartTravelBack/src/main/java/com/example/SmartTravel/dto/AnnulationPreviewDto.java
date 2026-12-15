package com.example.SmartTravel.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnnulationPreviewDto {
    private int fraisPourcent;
    private BigDecimal montantFrais;
    private BigDecimal montantRembourse;
    private String devise;
}
