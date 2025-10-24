package com.example.RevivePro.RevivePro.dto;

import lombok.Data;

@Data
public class HospitalAddRequest {
    private String placeId;
    private String name;
    private String address;
    private double latitude;
    private double longitude;

    // Your application's custom data
    private int availableAmbulanceCount;
    private String phone;
}
