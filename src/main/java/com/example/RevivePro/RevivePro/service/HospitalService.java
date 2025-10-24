package com.example.RevivePro.RevivePro.service;

import com.example.RevivePro.RevivePro.Repository.HospitalRepository;
import com.example.RevivePro.RevivePro.dto.HospitalAddRequest;
import com.example.RevivePro.RevivePro.dto.HospitalRegistrationRequest;
import com.example.RevivePro.RevivePro.model.Hospital;
import com.google.maps.model.DistanceMatrix;
import com.google.maps.model.DistanceMatrixElement;
import com.google.maps.model.DistanceMatrixRow;
import com.google.maps.model.LatLng;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class HospitalService {


    private static final Logger logger = LoggerFactory.getLogger(HospitalService.class);

    private final HospitalRepository hospitalRepository;
    private final GoogleMapService googleMapService; // Inject the GoogleMapService

    public HospitalService(HospitalRepository hospitalRepository, GoogleMapService googleMapService){
        this.hospitalRepository = hospitalRepository;
        this.googleMapService = googleMapService;
    }

    public Hospital registerNewHospital(HospitalRegistrationRequest request){
        logger.info("Attempting to register new Hospital: {}", request.getName());

        LatLng location = null;
        if(request.getLongitude() != null && request.getLatitude() != null){
            location = new LatLng(request.getLatitude(), request.getLongitude());
            logger.info("Using provided LatLng for hospital registration: ({}, {})",request.getLatitude(), request.getLongitude());
        } else if (request.getAddress() != null && !request.getAddress().isEmpty()) {
            // if no LatLng, try to geocode the address
            location  = googleMapService.geocodeAddress(request.getAddress());
            if(location == null){
                logger.error("Hospital registration failed: could not geocode address '{}'",request.getAddress());
                throw new RuntimeException("Could not determine location for the provided address. ");
            }
            else{
                logger.error("Hospital registration failed: Address or LatLng must be provided.");
                throw new RuntimeException("Address or map location (lat/lng) is required");
            }
        }

        //create new hospital entity
        Hospital hospital = new Hospital();
        hospital.setName(request.getName());
        hospital.setAddress(request.getAddress());
        hospital.setLatitude(location.lat);
        hospital.setLongitude(location.lng);
        hospital.setPhoneNumber(request.getPhoneNumber());
        hospital.setWebSite(request.getWebsite());
        hospital.setWebSite(request.getWebsite());
        hospital.setAvailableAmbulanceCount(request.getAvailableAmbulanceCount() != null ? Integer.valueOf(request.getAvailableAmbulanceCount()) : 0);
        hospital.setVerified(false);

        Hospital savedHospital = hospitalRepository.save(hospital);
        logger.info("Hospital '{}' registered successfully with ID: {} ", savedHospital.getName(), savedHospital.getId());
        return savedHospital;
    }

    @Transactional
    public Hospital addHospital(HospitalAddRequest request) {
         // Optional: You could add a check here to prevent adding a duplicate hospital
//         if (hospitalRepository.findByPlaceId(request.getPlaceId()).isPresent()) {
//             throw new RuntimeException("This hospital has already been added.");
//         }

        logger.info("Adding new hospital '{}' from admin dashboard.", request.getName());

        Hospital newHospital = new Hospital();
        newHospital.setName(request.getName());
        newHospital.setAddress(request.getAddress());
        newHospital.setLatitude(request.getLatitude());
        newHospital.setLongitude(request.getLongitude());
        newHospital.setPhoneNumber(request.getPhone());
        newHospital.setAvailableAmbulanceCount(request.getAvailableAmbulanceCount());
        // You might want to add a placeId field to your Hospital model to store this
        // newHospital.setPlaceId(request.getPlaceId());

        // Set other default fields if necessary
        newHospital.setVerified(true); // Assuming admins add verified hospitals

        return hospitalRepository.save(newHospital);
    }

    @Transactional
    public Hospital updateAmbulanceCount(Long hospitalId, Integer newCount){
        logger.info("Attempting to update the ambulance count for Hospital ID: {} to {}", hospitalId, newCount);
        return hospitalRepository.findById(hospitalId)
                .map(hospital ->{
                    hospital.setAvailableAmbulanceCount(newCount != null ? newCount : 0);
                    Hospital updatedHospital = hospitalRepository.save(hospital);
                    logger.info("Ambulance count for Hospital ID: {} updated to {}" , hospital, newCount);
                    return updatedHospital;
                })
                .orElseThrow(()->{
                    logger.warn("Hospital not found for ID: {}",hospitalId);
                    return new RuntimeException("Hospital not found with id : " + hospitalId);
                });
    }

    public List<Hospital> findAllHospital(){
        logger.info("Fetching all hospitals");
        return hospitalRepository.findAll();
    }

    public Optional<Hospital> findHospitalById(Long id) {
        logger.info("Attempting to find hospital by ID: {}", id);
        return hospitalRepository.findById(id);
    }

    public List<Hospital> findNearestHospital(double userLat, double userLng){
        logger.info("Finding nearest hospital to user location: ({}, {})" ,userLat, userLng);

        // 1. fetch all hospital from the database
        List<Hospital> allHospital = hospitalRepository.findAll();
        if(allHospital.isEmpty()){
            logger.warn("No hospital found in the database");
            return List.of(); // return empty list if no hospitals exists
        }

        // 2. Prepare destination for Distance Matrix API call
        LatLng[] destinationLatLng = allHospital.stream()
                .map(h ->new LatLng(h.getLatitude(), h.getLongitude()))
                .toArray(LatLng[]::new);

        // 3. Call google Maps distance Matrix API
        DistanceMatrix distanceMatrix = googleMapService.getDistanceMatrix(userLat, userLng, destinationLatLng);

        // 4. Process Distance Matrix result
        if(distanceMatrix != null && distanceMatrix.rows.length >0 && distanceMatrix.rows[0].elements.length >0){
            DistanceMatrixRow row = distanceMatrix.rows[0]; // Assuming only one origin

            for(int i = 0;i<allHospital.size();i++){
                Hospital hospital = allHospital.get(i);
                DistanceMatrixElement element = row.elements[i];

                // Check if the element status is OK (Meaning a route was found)
                if(element.status == com.google.maps.model.DistanceMatrixElementStatus.OK){
                    // You might want to add these field to your Hospital entity temporarily
                    // or create a DTO for displaying result with distance/duration
                    // for simplicity, we'll just log and sort bases on duration
                    // In a real app, you'd transfer these to a response DTO
                    logger.debug("Hospital: {}, Distance: {}, Duration: {}",
                            hospital.getName(), element.distance.humanReadable, element.duration.humanReadable);

                    // Add transient properties or create a custom DTO to hold distance/duration
                    // For now, we'll use a custom comparator based on duration values.
                    // To pass this to the frontend, you'd typically create a new DTO like HospitalResponseDTO
                    // that include these fields.

                    hospital.setDistanceInMeter(element.distance.inMeters);
                    hospital.setDurationInSecond(element.duration.inSeconds);

                }
                else{
                    logger.warn("Distance Matrix element status not OK for hospital {} :{}", hospital.getName(), element.status);

                    hospital.setDistanceInMeter(Long.MAX_VALUE);
                    hospital.setDurationInSecond(Long.MAX_VALUE);
                }
            }

            // 5. Sort hospital by duration (shortest travel time first)
            // Filter out hospitals that couldn't be routed (if you set them to MAX_VALUE)
            List<Hospital> sortedHospital = allHospital.stream()
                    .filter(h->h.getDurationInSecond() != null && h.getDurationInSecond() != Long.MAX_VALUE)
                    .sorted(Comparator.comparing(Hospital::getDurationInSecond))
                    .collect(Collectors.toList());

            allHospital.stream()
                    .filter(h->h.getDurationInSecond() == null && h.getDurationInSecond() == Long.MAX_VALUE)
                    .forEach(sortedHospital::add);
            logger.info("Found and sorted {} nearest hospital.", sortedHospital.size());
            return sortedHospital;
        }
        else{
            logger.warn("Distance Matrix API returned no valid results for user location ({},{}).",userLat, userLng);
            return List.of();
        }

        
    }
}
