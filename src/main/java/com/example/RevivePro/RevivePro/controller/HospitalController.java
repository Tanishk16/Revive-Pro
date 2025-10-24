package com.example.RevivePro.RevivePro.controller;

import com.example.RevivePro.RevivePro.dto.AmbulanceCountUpdateRequest;
import com.example.RevivePro.RevivePro.dto.HospitalAddRequest;
import com.example.RevivePro.RevivePro.dto.HospitalRegistrationRequest;
import com.example.RevivePro.RevivePro.model.Hospital;
import com.example.RevivePro.RevivePro.service.HospitalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/hospitals")
public class HospitalController {
    private final HospitalService hospitalService;

    public HospitalController(HospitalService hospitalService){
        this.hospitalService = hospitalService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerHospital(@RequestBody HospitalRegistrationRequest request){
        try{
            Hospital registerHospital = hospitalService.registerNewHospital(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(registerHospital);
        }
        catch (RuntimeException e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PutMapping("/{id}/ambulance-count")
    public ResponseEntity<?> updateAmbulanceCount(@PathVariable Long id, @RequestBody AmbulanceCountUpdateRequest request){
        try{
            Hospital updatedHospital = hospitalService.updateAmbulanceCount(id, request.getAvailableAmbulanceCount());
            return ResponseEntity.ok(updatedHospital);
        }
        catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping // Handles all GET request for /api/hospitals
    public ResponseEntity<List<Hospital>> getAllHospital(){
        List<Hospital> hospitals = hospitalService.findAllHospital();
        return ResponseEntity.ok(hospitals);
    }

    @PostMapping("/add")
    public ResponseEntity<Hospital> addHospital(@RequestBody HospitalAddRequest request) {
        Hospital savedHospital = hospitalService.addHospital(request);
        return new ResponseEntity<>(savedHospital, HttpStatus.CREATED);
    }

    @GetMapping("/nearest")
    public ResponseEntity<List<Hospital>> findNearestHospital(@RequestParam double userLat, @RequestParam double userLng){
        List<Hospital> nearestHospital = hospitalService.findNearestHospital(userLat, userLng);
        return ResponseEntity.ok(nearestHospital);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Hospital> getHospitalById(@PathVariable Long id){
        Optional<Hospital> hospital = hospitalService.findHospitalById(id);
        return hospital.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
