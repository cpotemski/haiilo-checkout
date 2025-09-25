package com.haiilo.checkout.api;

import com.haiilo.checkout.session.SessionService;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CheckoutControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SessionService sessionService;

    @Test
    void addCartItemReturnsUpdatedSummary() throws Exception {
        String sessionId = sessionService.createSession();

        mockMvc.perform(post("/checkout/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .cookie(new Cookie("sessionId", sessionId))
                        .content("{\"sku\":\"APPLE\",\"qty\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].sku").value("APPLE"))
                .andExpect(jsonPath("$.items[0].qty").value(2))
                .andExpect(jsonPath("$.items[0].offer.sku").value("APPLE"))
                .andExpect(jsonPath("$.items[0].offer.type").value("MULTI_BUY"))
                .andExpect(jsonPath("$.items[0].savings").value(15))
                .andExpect(jsonPath("$.total").value(45));
    }
}
