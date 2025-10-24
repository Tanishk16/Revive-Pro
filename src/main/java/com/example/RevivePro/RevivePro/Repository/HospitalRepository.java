package com.example.RevivePro.RevivePro.Repository;

import com.example.RevivePro.RevivePro.model.Hospital;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HospitalRepository extends JpaRepository<Hospital, Long> {
    List<Hospital> findByAvailableAmbulanceCountGreaterThan(Integer count);
}
