package com.travely.engagement.attraction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "known_attractions")
@Getter
@Setter
@NoArgsConstructor
public class KnownAttraction {

    @Id
    @Column(name = "attraction_id")
    private Long attractionId;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "location_name", nullable = false, length = 100)
    private String locationName;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
