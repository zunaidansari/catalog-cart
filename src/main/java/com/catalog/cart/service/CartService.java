package com.catalog.cart.service;

import com.catalog.cart.model.Cart;
import com.catalog.cart.model.CartItem;
import com.catalog.cart.model.Product;
import com.catalog.cart.repo.CartRepository;
import com.catalog.cart.repo.CartItemRepository;
import com.catalog.cart.repo.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Optional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final CartItemRepository itemRepository;

    public CartService(
            CartRepository cartRepository,
            ProductRepository productRepository,
            CartItemRepository itemRepository
    ) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.itemRepository = itemRepository;
    }

    public Cart getOrCreateCart(String ownerId) {
        Cart cart = cartRepository.findByOwnerId(ownerId)
                .orElseGet(() -> cartRepository.save(
                        Cart.builder()
                                .ownerId(ownerId)
                                .createdAt(Instant.now())
                                // optional: .items(new ArrayList<>()) if not using @Builder.Default
                                .build()
                ));

        if (cart.getItems() == null) {
            cart.setItems(new ArrayList<>());
        }
        return cart;
    }

    @Transactional
    public Cart addToCart(String ownerId, Long productId, Integer qty) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getStock() < qty) {
            throw new RuntimeException("Not enough stock");
        }

        Cart cart = getOrCreateCart(ownerId);

        CartItem existing = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(productId))
                .findFirst()
                .orElse(null);

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + qty);
            itemRepository.save(existing);
        } else {
            CartItem item = CartItem.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .unitPrice(product.getPrice())
                    .quantity(qty)
                    .cart(cart)
                    .build();

            cart.getItems().add(item);
            itemRepository.save(item);
        }

        return cartRepository.save(cart);
    }

    @Transactional
    public Cart removeFromCart(String ownerId, Long productId) {
        Cart cart = getOrCreateCart(ownerId);

        cart.getItems().removeIf(i -> i.getProductId().equals(productId));

        return cartRepository.save(cart);
    }

    @Transactional
    public boolean clearCart(String ownerId) {
        return cartRepository.findByOwnerId(ownerId)
                .map(cart -> { cartRepository.delete(cart); return true; })
                .orElse(false);
    }

    public Optional<Cart> getCartIfExists(String ownerId) {
        return cartRepository.findByOwnerId(ownerId);
    }

    @Transactional
    public void deleteCart(String ownerId) {
        cartRepository.findByOwnerId(ownerId).ifPresent(cartRepository::delete);
    }
}
