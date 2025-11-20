package com.catalog.cart.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;
    private String productName;
    private Double unitPrice;
    private Integer quantity;

    @ManyToOne(fetch = FetchType.LAZY)
    private Cart cart;
}
