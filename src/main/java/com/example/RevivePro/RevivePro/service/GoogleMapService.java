package com.example.RevivePro.RevivePro.service;

import com.google.maps.DistanceMatrixApi;
import com.google.maps.GeoApiContext;
import com.google.maps.GeocodingApi;
import com.google.maps.errors.ApiException;
import com.google.maps.model.DistanceMatrix;
import com.google.maps.model.GeocodingResult;
import com.google.maps.model.LatLng;
import com.google.maps.model.TravelMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Service
public class GoogleMapService {

    private static final Logger logger = LoggerFactory.getLogger(GoogleMapService.class);

    private final GeoApiContext geoApiContext;

    public GoogleMapService(@Value("${google.map.api.key}") String apikey){
        this.geoApiContext = new GeoApiContext.Builder()
                .apiKey(apikey)
                .connectTimeout(1, TimeUnit.SECONDS)
                .readTimeout(1, TimeUnit.SECONDS)
                .build();
    }

    public LatLng geocodeAddress(String address){
        try{
            GeocodingResult[] results = GeocodingApi.geocode(geoApiContext, address).await();

            if(results != null && results.length > 0){
                logger.info("Successfully geocoded address : {} to latLan: {} ", address, results[0].geometry.location);
                return results[0].geometry.location;
            }
            else{
                logger.warn("Geocoding failed: No result found for address {}" , address);
                return null;
            }
        }
        catch (ApiException e){
            logger.error("Google Map Geocoding API error for address {} : {}", address, e.getMessage());
        }
        catch (InterruptedException e){
            logger.error("Geocoding interrupted for address {} : {}", address,e.getMessage());
            Thread.currentThread().interrupt();
        }
        catch (IOException e){
            logger.error("IO error during geocoding for address {}: {}", address, e.getMessage());
        }
        return null;
    }

    public DistanceMatrix getDistanceMatrix(double originLat, double originLng, LatLng[] destinationLatLng){
        if(destinationLatLng == null || destinationLatLng.length == 0){
            logger.warn("No destination LatLng found to calculate distance matrix");
            return null;
        }
         try {
             LatLng origin = new LatLng(originLat, originLng);

             DistanceMatrix result = DistanceMatrixApi.newRequest(geoApiContext)
                     .origins(origin)
                     .destinations(destinationLatLng)
                     .mode(TravelMode.DRIVING)
                     .await();

             logger.info("SuccessFully calculated distance matrix from origin({},{}) to {} destination. ",
                     originLat, originLng, destinationLatLng);
             return result;
         }
         catch (ApiException e){
             logger.error("Google map Distance Matrix API error : {}", e.getMessage() );
         }
         catch (InterruptedException e){
             logger.error("Distance matrix calculated interrupted : {}", e.getMessage());
             Thread.currentThread().interrupt();
         }
         catch (IOException e){
             logger.error("IO error during distance matrix calculation: {}",e.getMessage());
         }
         return null;
    }




}
