package com.haiilo.checkout.api;

import com.haiilo.checkout.api.generated.CheckoutApi;
import com.haiilo.checkout.api.generated.model.AddItemRequest;
import com.haiilo.checkout.api.generated.model.CartSummary;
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

@RestController
public class CheckoutController implements CheckoutApi {

    @Override
    public ResponseEntity<CartSummary> addCartItem(
            @NotNull @RequestHeader(value = "X-Session-Id", required = true) String xSessionId,
            @Valid @RequestBody AddItemRequest addItemRequest
    ) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @Override
    public ResponseEntity<CartSummary> getCartSummary(
            @NotNull @RequestHeader(value = "X-Session-Id", required = true) String xSessionId
    ) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @Override
    public ResponseEntity<CartSummary> removeCartItem(
            @NotNull @RequestHeader(value = "X-Session-Id", required = true) String xSessionId,
            @PathVariable("sku") String sku,
            @Min(1) @RequestParam(value = "qty", required = false) Integer qty
    ) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }
}
