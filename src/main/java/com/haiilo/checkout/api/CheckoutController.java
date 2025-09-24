package com.haiilo.checkout.api;

import com.haiilo.checkout.api.generated.CheckoutApi;
import com.haiilo.checkout.api.generated.model.AddItemRequest;
import com.haiilo.checkout.api.generated.model.CartSummary;
import com.haiilo.checkout.api.generated.model.SummaryItem;
import com.haiilo.checkout.cart.Cart;
import com.haiilo.checkout.cart.CartLine;
import com.haiilo.checkout.cart.CartService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
public class CheckoutController implements CheckoutApi {

    private final CartService cartService;

    public CheckoutController(CartService cartService) {
        this.cartService = cartService;
    }

    @Override
    public ResponseEntity<CartSummary> addCartItem(
            @NotNull @RequestHeader(value = "X-Session-Id") String xSessionId,
            @Valid @RequestBody AddItemRequest addItemRequest
    ) {
        Cart cart = cartService.addItem(xSessionId, addItemRequest.getSku(), addItemRequest.getQty());
        return ResponseEntity.ok(toSummary(cart));
    }

    @Override
    public ResponseEntity<CartSummary> getCartSummary(
            @NotNull @RequestHeader(value = "X-Session-Id") String xSessionId
    ) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @Override
    public ResponseEntity<CartSummary> removeCartItem(
            @NotNull @RequestHeader(value = "X-Session-Id") String xSessionId,
            @PathVariable("sku") String sku,
            @Min(1) @RequestParam(value = "qty", required = false) Integer qty
    ) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    private CartSummary toSummary(Cart cart) {
        List<SummaryItem> items = cart.getItems().stream()
                .map(this::toSummaryItem)
                .collect(Collectors.toList());

        CartSummary summary = new CartSummary();
        summary.setItems(items);
        summary.setTotal(0);
        return summary;
    }

    private SummaryItem toSummaryItem(CartLine line) {
        SummaryItem item = new SummaryItem();
        item.setSku(line.sku());
        item.setName(line.sku());
        item.setQty(line.quantity());
        item.setUnitPrice(0);
        item.setLineTotal(0);
        item.setSavings(0);
        return item;
    }
}
