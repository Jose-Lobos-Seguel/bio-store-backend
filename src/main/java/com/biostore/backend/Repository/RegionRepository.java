package com.biostore.backend.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.biostore.backend.Model.Region;

public interface RegionRepository extends JpaRepository<Region, Integer>{
    
}
