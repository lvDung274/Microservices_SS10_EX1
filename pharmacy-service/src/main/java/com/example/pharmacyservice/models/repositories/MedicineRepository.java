package com.example.pharmacyservice.models.repositories;

import com.example.pharmacyservice.models.entities.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {
}
