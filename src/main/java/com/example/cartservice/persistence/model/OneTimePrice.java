package com.example.cartservice.persistence.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@DiscriminatorValue("ONE_TIME")
@Getter
@Setter
@NoArgsConstructor
public class OneTimePrice extends Price {

    public OneTimePrice(BigDecimal amount) {
        super(null, amount);
    }
}
