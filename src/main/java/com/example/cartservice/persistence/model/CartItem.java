package com.example.cartservice.persistence.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.util.UUID;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "cart_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
// This represents a line item. Note the @ManyToOne back to Cart.
public class CartItem {

	@Id
	@UuidGenerator
	private UUID id;

	@NotNull
	@Column(nullable = false)
	private String offerId;

	@NotNull
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private ActionType action;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "cart_id", nullable = false)
	private Cart cart;

	// Polymorphic relationship to Price
	@OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
	@JoinColumn(name = "price_id", nullable = false)
	private Price price;
}
