package com.haiilo.checkout.api;

import com.haiilo.checkout.api.generated.CheckoutApi;
import com.haiilo.checkout.api.generated.model.AddItemRequest;
import com.haiilo.checkout.api.generated.model.CartSummary;
import com.haiilo.checkout.api.generated.model.SummaryItem;
import com.haiilo.checkout.cart.CartService;
import com.haiilo.checkout.cart.CartSummaryItem;
import com.haiilo.checkout.cart.CartSummaryResult;
import com.haiilo.checkout.cart.CartSummaryService;
import com.haiilo.checkout.session.SessionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.openapitools.jackson.nullable.JsonNullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@Validated
public class CheckoutController implements CheckoutApi {

    private final CartService cartService;
    private final CartSummaryService cartSummaryService;
    private final SessionService sessionService;

    public CheckoutController(CartService cartService,
                              CartSummaryService cartSummaryService,
                              SessionService sessionService) {
        this.cartService = cartService;
        this.cartSummaryService = cartSummaryService;
        this.sessionService = sessionService;
    }

    @Override
    public ResponseEntity<CartSummary> addCartItem(
            @NotNull @RequestHeader(value = "X-Session-Id") String xSessionId,
            @Valid @RequestBody AddItemRequest addItemRequest
    ) {
        sessionService.requireSession(xSessionId);
        if (!StringUtils.hasText(addItemRequest.getSku())) {
            throw new IllegalArgumentException("SKU must not be blank");
        }
        CartSummaryResult summary = cartSummaryService.summarize(
                cartService.addItem(xSessionId, addItemRequest.getSku(), addItemRequest.getQty())
        );
        return ResponseEntity.ok(toSummary(summary));
    }

    @Override
    public ResponseEntity<CartSummary> getCartSummary(
            @NotNull @RequestHeader(value = "X-Session-Id") String xSessionId
    ) {
        sessionService.requireSession(xSessionId);
        CartSummaryResult summary = cartSummaryService.summarize(cartService.getCart(xSessionId));
        return ResponseEntity.ok(toSummary(summary));
    }

    @Override
    public ResponseEntity<CartSummary> removeCartItem(
            @NotNull @RequestHeader(value = "X-Session-Id") String xSessionId,
            @PathVariable("sku") String sku,
            @Min(1) @Valid @RequestParam(value = "qty", required = false) Integer qty
    ) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    private CartSummary toSummary(CartSummaryResult summaryResult) {
        List<SummaryItem> items = summaryResult.items().stream()
                .map(this::toSummaryItem)
                .collect(Collectors.toList());

        CartSummary summary = new CartSummary();
        summary.setItems(items);
        summary.setTotal(summaryResult.total());
        return summary;
    }

    private SummaryItem toSummaryItem(CartSummaryItem summaryItem) {
        SummaryItem item = new SummaryItem();
        item.setSku(summaryItem.sku());
        item.setName(summaryItem.name());
        item.setQty(summaryItem.quantity());
        item.setUnitPrice(summaryItem.unitPrice());
        item.setOffer(null);
        item.setLineTotal(summaryItem.lineTotal());
        item.setSavings(summaryItem.savings());
        return item;
    }
}
