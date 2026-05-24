package com.example.seckill.controller;

import com.example.seckill.dto.SeckillRequest;
import com.example.seckill.dto.SeckillResponse;
import com.example.seckill.service.SeckillService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SeckillController.class)
class SeckillControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SeckillService seckillService;

    private SeckillRequest validRequest;
    private SeckillResponse successResponse;
    private SeckillResponse failureResponse;

    @BeforeEach
    void setUp() {
        validRequest = new SeckillRequest();
        validRequest.setProductId(1L);
        validRequest.setQuantity(1);
        validRequest.setUserId(1001L);

        successResponse = SeckillResponse.success("ORDER-1-1001-123456789", 1L, 1);
        failureResponse = SeckillResponse.failure("Insufficient stock");
    }

    @Test
    void seckill_Success() throws Exception {
        when(seckillService.seckill(any(SeckillRequest.class))).thenReturn(successResponse);

        mockMvc.perform(post("/api/seckill/order")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.orderId").value("ORDER-1-1001-123456789"))
                .andExpect(jsonPath("$.productId").value(1))
                .andExpect(jsonPath("$.quantity").value(1));
    }

    @Test
    void seckill_Failure() throws Exception {
        when(seckillService.seckill(any(SeckillRequest.class))).thenReturn(failureResponse);

        mockMvc.perform(post("/api/seckill/order")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Insufficient stock"));
    }

    @Test
    void seckill_InvalidRequest() throws Exception {
        SeckillRequest invalidRequest = new SeckillRequest();
        // Missing required fields

        mockMvc.perform(post("/api/seckill/order")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void preloadStock_Success() throws Exception {
        mockMvc.perform(post("/api/seckill/stock/1")
                .param("stock", "100"))
                .andExpect(status().isOk());
    }

    @Test
    void getStock_Success() throws Exception {
        when(seckillService.getStock(1L)).thenReturn(50);

        mockMvc.perform(get("/api/seckill/stock/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("50"));
    }

    @Test
    void healthCheck_Success() throws Exception {
        mockMvc.perform(get("/api/seckill/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Seckill service is running"));
    }
}