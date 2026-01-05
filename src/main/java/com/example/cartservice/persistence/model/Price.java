package com.example.cartservice.persistence.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "prices")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE) // We use to store both price types in one table called prices
@DiscriminatorColumn(name = "price_type", discriminatorType = DiscriminatorType.STRING) // A discriminator column price_type distinguishes them
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public abstract class Price {

    @Id
    @UuidGenerator
    private UUID id;

    @NotNull
    @DecimalMin("0.00")
    @Column(nullable = false)
    private BigDecimal amount;
    
}
