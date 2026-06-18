package com.enviro.assessment.junior.thabiso.model;

import com.enviro.assessment.junior.thabiso.util.EncryptedStringConverter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Represents an investor in the Enviro365 system.
 * Sensitive fields (idNumber, email, firstName, lastName)
 * are encrypted at rest using AES-256.
 */
@Entity
@Table(name = "investors")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Investor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * South African ID number (13 digits).
     * This is the real-world business identifier.
     * Stored encrypted in the database.
     */
    @Convert(converter = EncryptedStringConverter.class)
    @Column(nullable = false, unique = true)
    private String idNumber;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(nullable = false)
    private String firstName;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(nullable = false)
    private String lastName;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(nullable = false, unique = true)
    private String email;

    /**
     * Age is NOT encrypted — it is used in business rule
     * calculations (retirement withdrawal requires age > 65)
     * and does not constitute personally identifiable information.
     */
    @Column(nullable = false)
    private int age;

    // One investor can have many investment products
    @OneToMany(mappedBy = "investor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<InvestmentProduct> products;
}