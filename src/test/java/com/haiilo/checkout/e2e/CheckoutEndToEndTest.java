package com.haiilo.checkout.e2e;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.haiilo.checkout.api.generated.model.AddItemRequest;
import com.haiilo.checkout.api.generated.model.CartSummary;
import com.haiilo.checkout.api.generated.model.ErrorResponse;
import com.haiilo.checkout.api.generated.model.Offer;
import com.haiilo.checkout.api.generated.model.SessionResponse;
import com.haiilo.checkout.api.generated.model.SummaryItem;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CheckoutEndToEndTest {

    private static final String SKU_APPLE = "APPLE";
    private static final String SKU_BANANA = "BANANA";
    private static final String SKU_KIWI = "KIWI";
    private static final String UNKNOWN_SKU = "MISSING";

    private static final int PRICE_APPLE = 30;
    private static final int PRICE_BANANA = 50;
    private static final int PRICE_KIWI = 20;
    private static final int APPLE_OFFER_QTY = 2;
    private static final int APPLE_OFFER_PRICE = 45;
    private static final int BANANA_OFFER_QTY = 3;
    private static final int BANANA_OFFER_PRICE = 130;

    @LocalServerPort
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void completesCheckoutFlowAndKeepsSessionsIsolated() throws Exception {
        E2EClient client = newClient();

        SessionResponse session = client.createSession();
        assertThat(session.getSessionId()).isNotBlank();

        CartSummary afterApple = client.addItem(SKU_APPLE, APPLE_OFFER_QTY);
        assertThat(afterApple.getTotal()).isEqualTo(APPLE_OFFER_PRICE);

        client.addItem(SKU_BANANA, BANANA_OFFER_QTY + 2);
        CartSummary finalSummary = client.addItem(SKU_KIWI, 1);

        Map<String, SummaryItem> bySku = indexBySku(finalSummary);
        assertThat(bySku).hasSize(3);

        SummaryItem apples = bySku.get(SKU_APPLE);
        assertThat(apples.getQty()).isEqualTo(APPLE_OFFER_QTY);
        assertThat(apples.getUnitPrice()).isEqualTo(PRICE_APPLE);
        assertThat(apples.getLineTotal()).isEqualTo(APPLE_OFFER_PRICE);
        assertThat(apples.getSavings()).isEqualTo((PRICE_APPLE * APPLE_OFFER_QTY) - APPLE_OFFER_PRICE);
        assertThat(apples.getOffer().isPresent()).isTrue();
        Offer appleOffer = apples.getOffer().get();
        assertThat(appleOffer.getType()).isEqualTo(Offer.TypeEnum.MULTI_BUY);
        assertThat(appleOffer.getQty()).isEqualTo(APPLE_OFFER_QTY);
        assertThat(appleOffer.getPrice()).isEqualTo(APPLE_OFFER_PRICE);

        SummaryItem bananas = bySku.get(SKU_BANANA);
        int expectedBananaTotal = BANANA_OFFER_PRICE + (PRICE_BANANA * 2);
        int expectedBananaSavings = (PRICE_BANANA * (BANANA_OFFER_QTY + 2)) - expectedBananaTotal;
        assertThat(bananas.getQty()).isEqualTo(BANANA_OFFER_QTY + 2);
        assertThat(bananas.getUnitPrice()).isEqualTo(PRICE_BANANA);
        assertThat(bananas.getLineTotal()).isEqualTo(expectedBananaTotal);
        assertThat(bananas.getSavings()).isEqualTo(expectedBananaSavings);
        assertThat(bananas.getOffer().isPresent()).isTrue();
        Offer bananaOffer = bananas.getOffer().get();
        assertThat(bananaOffer.getType()).isEqualTo(Offer.TypeEnum.MULTI_BUY);
        assertThat(bananaOffer.getQty()).isEqualTo(BANANA_OFFER_QTY);
        assertThat(bananaOffer.getPrice()).isEqualTo(BANANA_OFFER_PRICE);

        SummaryItem kiwis = bySku.get(SKU_KIWI);
        assertThat(kiwis.getQty()).isEqualTo(1);
        assertThat(kiwis.getUnitPrice()).isEqualTo(PRICE_KIWI);
        assertThat(kiwis.getLineTotal()).isEqualTo(PRICE_KIWI);
        assertThat(kiwis.getSavings()).isZero();
        assertThat(kiwis.getOffer().isPresent()).isFalse();

        int expectedTotal = APPLE_OFFER_PRICE + expectedBananaTotal + PRICE_KIWI;
        assertThat(finalSummary.getTotal()).isEqualTo(expectedTotal);

        CartSummary viaSummary = client.summary();
        Map<String, SummaryItem> viaSku = indexBySku(viaSummary);
        assertThat(viaSku.keySet()).isEqualTo(bySku.keySet());
        bySku.forEach((sku, item) -> assertSummaryItemsEqual(item, viaSku.get(sku)));

        E2EClient otherClient = newClient();
        otherClient.createSession();
        CartSummary otherSummary = otherClient.summary();
        assertThat(otherSummary.getItems()).isEmpty();
        assertThat(otherSummary.getTotal()).isZero();
    }

    @Test
    void validatesSessionAndInputErrors() throws Exception {
        E2EClient client = newClient();

        HttpResponse<String> unauthorizedSummary = client.getRaw("/checkout/summary");
        assertThat(unauthorizedSummary.statusCode()).isEqualTo(HttpStatus.UNAUTHORIZED.value());
        ErrorResponse sessionError = read(unauthorizedSummary, ErrorResponse.class);
        assertThat(sessionError.getCode()).isEqualTo("SESSION_NOT_FOUND");

        client.createSession();

        HttpResponse<String> unknownProductResponse = client.postRaw("/checkout/items", new AddItemRequest(UNKNOWN_SKU, 1));
        assertThat(unknownProductResponse.statusCode()).isEqualTo(HttpStatus.NOT_FOUND.value());
        ErrorResponse unknownProductError = read(unknownProductResponse, ErrorResponse.class);
        assertThat(unknownProductError.getCode()).isEqualTo("UNKNOWN_PRODUCT");

        HttpResponse<String> invalidQuantityResponse = client.postRaw("/checkout/items", new AddItemRequest(SKU_APPLE, 0));
        assertThat(invalidQuantityResponse.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        ErrorResponse invalidQuantityError = read(invalidQuantityResponse, ErrorResponse.class);
        assertThat(invalidQuantityError.getCode()).isEqualTo("INVALID_QUANTITY");
    }

    private E2EClient newClient() {
        CookieManager cookieManager = new CookieManager();
        cookieManager.setCookiePolicy(CookiePolicy.ACCEPT_ALL);
        HttpClient httpClient = HttpClient.newBuilder()
                .cookieHandler(cookieManager)
                .build();
        return new E2EClient(httpClient);
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }

    private Map<String, SummaryItem> indexBySku(CartSummary summary) {
        return summary.getItems().stream()
                .collect(Collectors.toMap(SummaryItem::getSku, Function.identity()));
    }

    private void assertSummaryItemsEqual(SummaryItem expected, SummaryItem actual) {
        assertThat(actual).isNotNull();
        assertThat(actual.getSku()).isEqualTo(expected.getSku());
        assertThat(actual.getName()).isEqualTo(expected.getName());
        assertThat(actual.getQty()).isEqualTo(expected.getQty());
        assertThat(actual.getUnitPrice()).isEqualTo(expected.getUnitPrice());
        assertThat(actual.getLineTotal()).isEqualTo(expected.getLineTotal());
        assertThat(actual.getSavings()).isEqualTo(expected.getSavings());

        boolean expectedOfferPresent = expected.getOffer().isPresent();
        assertThat(actual.getOffer().isPresent()).isEqualTo(expectedOfferPresent);
        if (expectedOfferPresent) {
            Offer expectedOffer = expected.getOffer().get();
            Offer actualOffer = actual.getOffer().get();
            assertThat(actualOffer.getSku()).isEqualTo(expectedOffer.getSku());
            assertThat(actualOffer.getType()).isEqualTo(expectedOffer.getType());
            assertThat(actualOffer.getQty()).isEqualTo(expectedOffer.getQty());
            assertThat(actualOffer.getPrice()).isEqualTo(expectedOffer.getPrice());
        }
    }

    private <T> T read(HttpResponse<String> response, Class<T> type) throws JsonProcessingException {
        return objectMapper.readValue(response.body(), type);
    }

    private final class E2EClient {
        private final HttpClient httpClient;

        private E2EClient(HttpClient httpClient) {
            this.httpClient = httpClient;
        }

        private SessionResponse createSession() throws IOException, InterruptedException {
            HttpResponse<String> response = postRaw("/session", null);
            assertThat(response.statusCode()).isEqualTo(HttpStatus.CREATED.value());
            return read(response, SessionResponse.class);
        }

        private CartSummary addItem(String sku, int qty) throws IOException, InterruptedException {
            HttpResponse<String> response = postRaw("/checkout/items", new AddItemRequest(sku, qty));
            assertThat(response.statusCode()).isEqualTo(HttpStatus.OK.value());
            return read(response, CartSummary.class);
        }

        private CartSummary summary() throws IOException, InterruptedException {
            HttpResponse<String> response = getRaw("/checkout/summary");
            assertThat(response.statusCode()).isEqualTo(HttpStatus.OK.value());
            return read(response, CartSummary.class);
        }

        private HttpResponse<String> getRaw(String path) throws IOException, InterruptedException {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri(path))
                    .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                    .GET()
                    .build();
            return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        }

        private HttpResponse<String> postRaw(String path, Object body) throws IOException, InterruptedException {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(uri(path))
                    .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);

            if (body != null) {
                builder.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .POST(HttpRequest.BodyPublishers.ofString(serialize(body)));
            } else {
                builder.POST(HttpRequest.BodyPublishers.noBody());
            }

            return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        }

        private String serialize(Object body) throws JsonProcessingException {
            return objectMapper.writeValueAsString(body);
        }
    }
}

