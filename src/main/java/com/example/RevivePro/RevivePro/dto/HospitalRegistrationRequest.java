package com.example.RevivePro.RevivePro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HospitalRegistrationRequest {
    private String name;
    private String address;
    private Double longitude;
    private Double latitude;
    private String phoneNumber;
    private String website;
    private String availableAmbulanceCount;
}
