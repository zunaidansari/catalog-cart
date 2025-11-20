package com.catalog.cart.controller;

import com.catalog.cart.dto.AddToCartRequest;
import com.catalog.cart.model.Cart;
import com.catalog.cart.service.CartService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/add")
    public ResponseEntity<Cart> addToCart(@RequestBody AddToCartRequest req) {
        String owner = req.getOwnerId() == null ? "default" : req.getOwnerId();
        Cart cart = cartService.addToCart(owner, req.getProductId(), req.getQuantity());
        return ResponseEntity.ok(cart);
    }

    @DeleteMapping("/{ownerId}")
    public ResponseEntity<Void> removeCart(@PathVariable String ownerId) {
        cartService.deleteCart(ownerId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{ownerId}")
    public ResponseEntity<Cart> view(@PathVariable String ownerId) {
        Optional<Cart> cartOpt = cartService.getCartIfExists(ownerId);
        return cartOpt
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping("/clear")
    public ResponseEntity<Cart> clear(@RequestParam(required = false) String ownerId) {
        boolean deleted = cartService.clearCart(ownerId);
        return deleted ? ResponseEntity.noContent().build()
                : ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
}
