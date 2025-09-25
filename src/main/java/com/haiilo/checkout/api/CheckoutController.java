package com.haiilo.checkout.api;

import com.haiilo.checkout.api.generated.CheckoutApi;
import com.haiilo.checkout.api.generated.model.AddItemRequest;
import com.haiilo.checkout.api.generated.model.CartSummary;
import com.haiilo.checkout.api.generated.model.Offer;
import com.haiilo.checkout.api.generated.model.SummaryItem;
import com.haiilo.checkout.cart.CartService;
import com.haiilo.checkout.cart.CartSummaryItem;
import com.haiilo.checkout.cart.CartSummaryResult;
import com.haiilo.checkout.cart.CartSummaryService;
import com.haiilo.checkout.session.SessionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.stream.Collectors;

import java.util.List;
import org.openapitools.jackson.nullable.JsonNullable;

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
        item.setLineTotal(summaryItem.lineTotal());
        item.setSavings(summaryItem.savings());
        if (summaryItem.offer() != null) {
            Offer offer = new Offer();
            offer.setSku(summaryItem.offer().sku());
            offer.setType(Offer.TypeEnum.fromValue(summaryItem.offer().type().name()));
            offer.setQty(summaryItem.offer().quantity());
            offer.setPrice(summaryItem.offer().price());
            item.setOffer(JsonNullable.of(offer));
        } else {
            item.setOffer(JsonNullable.undefined());
        }
        return item;
    }
}
