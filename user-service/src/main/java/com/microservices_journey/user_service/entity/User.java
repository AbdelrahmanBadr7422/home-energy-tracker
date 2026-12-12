
package com.microservices_journey.user_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "users")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 100)
    private String surname;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(columnDefinition = "TEXT")
    private String address;

    @Column(nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean alerting;

    @Column(
            name = "energy_alerting_threshold",
            nullable = false,
            precision = 10,
            scale = 2,
            columnDefinition = "DECIMAL(10,2) DEFAULT 0.00"
    )
    private BigDecimal energyAlertingThreshold;
}
