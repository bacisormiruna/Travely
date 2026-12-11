package com.travely.engagement.attraction.repository;

import com.travely.engagement.attraction.KnownAttraction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KnownAttractionRepository extends JpaRepository<KnownAttraction, Long> {
}
