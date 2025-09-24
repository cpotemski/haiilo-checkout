package com.haiilo.checkout.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.haiilo.checkout.api.generated.model.AddItemRequest;
import com.haiilo.checkout.api.generated.model.CartSummary;
import com.haiilo.checkout.api.generated.model.SummaryItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CheckoutApiIntegrationTest {

    private static final String SKU_APPLE = "APPLE";
    private static final String SKU_BANANA = "BANANA";
    private static final String SKU_PEACH = "PEACH";
    private static final String SKU_KIWI = "KIWI";

    private static final int PRICE_APPLE = 30;
    private static final int PRICE_BANANA = 50;
    private static final int PRICE_PEACH = 60;
    private static final int PRICE_KIWI = 20;

    private static final int APPLE_OFFER_QTY = 2;
    private static final int APPLE_OFFER_PRICE = 45;
    private static final int BANANA_OFFER_QTY = 3;
    private static final int BANANA_OFFER_PRICE = 130;

    private static final String ERROR_INVALID_QUANTITY = "INVALID_QUANTITY";
    private static final String ERROR_UNKNOWN_PRODUCT = "UNKNOWN_PRODUCT";
    private static final String ERROR_SESSION_NOT_FOUND = "SESSION_NOT_FOUND";
    private static final String ERROR_PRODUCT_NOT_IN_CART = "PRODUCT_NOT_IN_CART";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String sessionId;

    @BeforeEach
    void setUp() throws Exception {
        sessionId = createSession();
    }

    @Test
    void addSingleProductWithoutOfferReturnsExpectedSummary() throws Exception {
        CartSummary summary = addItem(sessionId, SKU_PEACH, 2);

        assertThat(summary.getTotal()).isEqualTo(PRICE_PEACH * 2);
        assertThat(summary.getItems()).hasSize(1);

        SummaryItem peachLine = summary.getItems().getFirst();
        assertThat(peachLine.getSku()).isEqualTo(SKU_PEACH);
        assertThat(peachLine.getQty()).isEqualTo(2);
        assertThat(peachLine.getUnitPrice()).isEqualTo(PRICE_PEACH);
        assertThat(peachLine.getLineTotal()).isEqualTo(PRICE_PEACH * 2);
        assertThat(peachLine.getSavings()).isZero();
        assertThat(peachLine.getOffer().isPresent()).isFalse();
    }

    @Test
    void appliesMultiBuyOfferOnExactBundle() throws Exception {
        CartSummary summary = addItem(sessionId, SKU_APPLE, APPLE_OFFER_QTY);

        assertThat(summary.getTotal()).isEqualTo(APPLE_OFFER_PRICE);
        SummaryItem appleLine = summary.getItems().getFirst();
        assertThat(appleLine.getLineTotal()).isEqualTo(APPLE_OFFER_PRICE);
        assertThat(appleLine.getSavings()).isEqualTo((PRICE_APPLE * APPLE_OFFER_QTY) - APPLE_OFFER_PRICE);
        assertThat(appleLine.getOffer().isPresent()).isTrue();
        assertThat(appleLine.getOffer().get().getQty()).isEqualTo(APPLE_OFFER_QTY);
        assertThat(appleLine.getOffer().get().getPrice()).isEqualTo(APPLE_OFFER_PRICE);
    }

    @Test
    void appliesMultiBuyOfferWithRemainderUnits() throws Exception {
        CartSummary summary = addItem(sessionId, SKU_BANANA, BANANA_OFFER_QTY + 2);

        int expectedTotal = BANANA_OFFER_PRICE + (PRICE_BANANA * 2);
        int expectedSavings = (PRICE_BANANA * (BANANA_OFFER_QTY + 2)) - expectedTotal;

        SummaryItem bananaLine = summary.getItems().getFirst();
        assertThat(bananaLine.getQty()).isEqualTo(BANANA_OFFER_QTY + 2);
        assertThat(bananaLine.getLineTotal()).isEqualTo(expectedTotal);
        assertThat(bananaLine.getSavings()).isEqualTo(expectedSavings);
        assertThat(bananaLine.getOffer().isPresent()).isTrue();
    }

    @Test
    void aggregatesMultipleProductsInSummary() throws Exception {
        addItem(sessionId, SKU_APPLE, APPLE_OFFER_QTY);
        CartSummary summary = addItem(sessionId, SKU_BANANA, BANANA_OFFER_QTY + 2);
        summary = addItem(sessionId, SKU_KIWI, 4);

        int expectedBananaTotal = BANANA_OFFER_PRICE + (PRICE_BANANA * 2);
        int expectedBananaSavings = (PRICE_BANANA * (BANANA_OFFER_QTY + 2)) - expectedBananaTotal;
        int expectedTotal = APPLE_OFFER_PRICE + expectedBananaTotal + (PRICE_KIWI * 4);

        assertThat(summary.getTotal()).isEqualTo(expectedTotal);
        assertThat(summary.getItems()).hasSize(3);

        Map<String, SummaryItem> bySku = summary.getItems().stream()
                .collect(Collectors.toMap(SummaryItem::getSku, item -> item));

        SummaryItem appleLine = bySku.get(SKU_APPLE);
        assertThat(appleLine.getQty()).isEqualTo(APPLE_OFFER_QTY);
        assertThat(appleLine.getLineTotal()).isEqualTo(APPLE_OFFER_PRICE);
        assertThat(appleLine.getSavings()).isEqualTo((PRICE_APPLE * APPLE_OFFER_QTY) - APPLE_OFFER_PRICE);

        SummaryItem bananaLine = bySku.get(SKU_BANANA);
        assertThat(bananaLine.getLineTotal()).isEqualTo(expectedBananaTotal);
        assertThat(bananaLine.getSavings()).isEqualTo(expectedBananaSavings);

        SummaryItem kiwiLine = bySku.get(SKU_KIWI);
        assertThat(kiwiLine.getQty()).isEqualTo(4);
        assertThat(kiwiLine.getLineTotal()).isEqualTo(PRICE_KIWI * 4);
        assertThat(kiwiLine.getSavings()).isZero();
    }

    @Test
    void summaryEndpointReflectsCurrentCartState() throws Exception {
        addItem(sessionId, SKU_APPLE, APPLE_OFFER_QTY);
        addItem(sessionId, SKU_KIWI, 1);

        CartSummary summary = getSummary(sessionId);

        assertThat(summary.getItems()).hasSize(2);
        assertThat(summary.getTotal()).isEqualTo(APPLE_OFFER_PRICE + PRICE_KIWI);
    }

    @Test
    void removingSpecificQuantityAdjustsLineTotals() throws Exception {
        addItem(sessionId, SKU_BANANA, BANANA_OFFER_QTY + 2);

        CartSummary summary = removeItem(sessionId, SKU_BANANA, 2);

        assertThat(summary.getItems()).hasSize(1);
        SummaryItem bananaLine = summary.getItems().getFirst();
        assertThat(bananaLine.getQty()).isEqualTo(BANANA_OFFER_QTY);
        assertThat(bananaLine.getLineTotal()).isEqualTo(BANANA_OFFER_PRICE);
    }

    @Test
    void removingMoreThanPresentDropsItemFromCart() throws Exception {
        addItem(sessionId, SKU_PEACH, 2);

        CartSummary summary = removeItem(sessionId, SKU_PEACH, 5);

        assertThat(summary.getItems()).isEmpty();
        assertThat(summary.getTotal()).isZero();
    }

    @Test
    void removingWithoutQuantityDeletesEntireLine() throws Exception {
        addItem(sessionId, SKU_KIWI, 3);

        CartSummary summary = removeItem(sessionId, SKU_KIWI, null);

        assertThat(summary.getItems()).isEmpty();
    }

    @Test
    void rejectsUnknownProductSku() throws Exception {
        mockMvc.perform(post("/checkout/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Session-Id", sessionId)
                        .content(objectMapper.writeValueAsString(new AddItemRequest("UNKNOWN", 1))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(ERROR_UNKNOWN_PRODUCT));
    }

    @Test
    void rejectsQuantitiesBelowOne() throws Exception {
        mockMvc.perform(post("/checkout/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Session-Id", sessionId)
                        .content(objectMapper.writeValueAsString(new AddItemRequest(SKU_APPLE, 0))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ERROR_INVALID_QUANTITY));
    }

    @Test
    void deletingNonexistentProductReturns404() throws Exception {
        mockMvc.perform(delete("/checkout/items/{sku}", SKU_KIWI)
                        .header("X-Session-Id", sessionId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(ERROR_PRODUCT_NOT_IN_CART));
    }

    @Test
    void summaryWithUnknownSessionReturns401() throws Exception {
        mockMvc.perform(get("/checkout/summary")
                        .header("X-Session-Id", "missing-session"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(ERROR_SESSION_NOT_FOUND));
    }

    @Test
    void sessionsAreIsolated() throws Exception {
        String otherSession = createSession();

        addItem(sessionId, SKU_KIWI, 1);
        addItem(otherSession, SKU_APPLE, APPLE_OFFER_QTY);

        CartSummary firstSummary = getSummary(sessionId);
        CartSummary secondSummary = getSummary(otherSession);

        assertThat(firstSummary.getItems()).extracting(SummaryItem::getSku).containsExactly(SKU_KIWI);
        assertThat(secondSummary.getItems()).extracting(SummaryItem::getSku).containsExactly(SKU_APPLE);
    }

    private String createSession() throws Exception {
        MvcResult result = mockMvc.perform(post("/session"))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).path("sessionId").asText();
    }

    private CartSummary addItem(String session, String sku, int qty) throws Exception {
        MvcResult result = mockMvc.perform(post("/checkout/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Session-Id", session)
                        .content(objectMapper.writeValueAsString(new AddItemRequest(sku, qty))))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        return objectMapper.readValue(result.getResponse().getContentAsString(), CartSummary.class);
    }

    private CartSummary getSummary(String session) throws Exception {
        MvcResult result = mockMvc.perform(get("/checkout/summary")
                        .header("X-Session-Id", session))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        return objectMapper.readValue(result.getResponse().getContentAsString(), CartSummary.class);
    }

    private CartSummary removeItem(String session, String sku, Integer qty) throws Exception {
        var requestBuilder = delete("/checkout/items/{sku}", sku)
                .header("X-Session-Id", session);
        if (qty != null) {
            requestBuilder.param("qty", Integer.toString(qty));
        }

        ResultActions action = mockMvc.perform(requestBuilder);

        MvcResult result = action
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        return objectMapper.readValue(result.getResponse().getContentAsString(), CartSummary.class);
    }
}
