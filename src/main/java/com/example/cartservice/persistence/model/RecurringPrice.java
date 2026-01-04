package com.example.cartservice.persistence.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@DiscriminatorValue("RECURRING")
@Getter
@Setter
@NoArgsConstructor
public class RecurringPrice extends Price {

    @NotNull
    private Integer recurrencePeriod; 

    @Enumerated(EnumType.STRING)
    @NotNull
    private RecurrenceUnit recurrenceUnit; 

    public RecurringPrice(BigDecimal amount, Integer recurrencePeriod, RecurrenceUnit recurrenceUnit) {
        super(null, amount);
        this.recurrencePeriod = recurrencePeriod;
        this.recurrenceUnit = recurrenceUnit;
    }
}
