package com.agripulse.farmasset.repository;

import com.agripulse.farmasset.entity.Farm;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FarmRepository extends JpaRepository<Farm, Long> {

    List<Farm> findByNameContainingIgnoreCase(String name);

    List<Farm> findByLocationContainingIgnoreCase(String location);
}
