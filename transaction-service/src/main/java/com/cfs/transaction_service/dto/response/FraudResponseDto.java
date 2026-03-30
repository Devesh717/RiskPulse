package com.cfs.transaction_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FraudResponseDto {

    private String decision;
    private int riskScore;
    private List<String> reasons;
}
