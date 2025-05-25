package com.bayzdelivery.controller;

import com.bayzdelivery.model.Delivery;
import com.bayzdelivery.model.dto.CompleteDeliveryRequest;
import com.bayzdelivery.model.dto.DeliveryCommissionOverview;
import com.bayzdelivery.model.dto.PickDeliveryRequest;
import com.bayzdelivery.model.projection.DeliveryManStatsIProjection;
import com.bayzdelivery.service.DeliveryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DeliveryController.class)
public class DeliveryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DeliveryService deliveryService;

    @Autowired
    private ObjectMapper objectMapper;

    private Delivery sampleDelivery;

    @BeforeEach
    public void setup() {
        sampleDelivery = new Delivery();
        sampleDelivery.setId(1L);
    }

    @Test
    public void testCreateAndProcessDelivery() throws Exception {
        PickDeliveryRequest request = new PickDeliveryRequest();
        request.setDeliveryManId(1L);
        request.setOrderId(1L);
        request.setDistance(10.0);
        request.setStartTime(Instant.now());

        Mockito.when(deliveryService.pickDelivery(Mockito.anyLong(), Mockito.anyLong(), Mockito.anyDouble(), Mockito.any())).thenReturn(sampleDelivery);

        mockMvc.perform(post("/deliveries/pick")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    public void testCompleteDelivery() throws Exception {
        CompleteDeliveryRequest request = new CompleteDeliveryRequest();
        request.setDeliveryManId(1L);
        request.setOrderId(1L);

        Mockito.when(deliveryService.completeDelivery(Mockito.anyLong(), Mockito.anyLong())).thenReturn(sampleDelivery);

        mockMvc.perform(post("/deliveries/complete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    public void testGetDeliveryById_Found() throws Exception {
        Mockito.when(deliveryService.findById(1L)).thenReturn(sampleDelivery);

        mockMvc.perform(get("/deliveries/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    public void testGetDeliveryById_NotFound() throws Exception {
        Mockito.when(deliveryService.findById(1L)).thenReturn(null);

        mockMvc.perform(get("/deliveries/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetCommissionOverview() throws Exception {
        String start = "2025-01-01T00:00:00Z";
        String end = "2025-01-31T23:59:59Z";

        DeliveryManStatsIProjection projection = new DeliveryManStatsIProjection() {
            public Long getDeliveryManID() {
                return 1L;
            }

            public Long getDeliveryCompletedNumber() {
                return 5L;
            }

            public String getDeliveryManName() {
                return "John Doe";
            }

            public Double getTotalCommission() {
                return 100.0;
            }

            public Double getAverageCommission() {
                return 20.0;
            }
        };

        DeliveryCommissionOverview overview = new DeliveryCommissionOverview();
        overview.setAverageCommissionOfAllDeliveryMans(15.0);
        overview.setTopDeliveryMans(List.of(projection));

        Mockito.when(deliveryService.getDeliveryCommissionOverview(
                Instant.parse(start), Instant.parse(end))).thenReturn(overview);

        mockMvc.perform(get("/deliveries/commission-overview")
                        .param("start-time", start)
                        .param("end-time", end))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.averageCommissionOfAllDeliveryMans").value(15.0))
                .andExpect(jsonPath("$.topDeliveryMans[0].deliveryManID").value(1))
                .andExpect(jsonPath("$.topDeliveryMans[0].deliveryManName").value("John Doe"));
    }

    @Test
    public void testGetCommissionOverview_InvalidDate() throws Exception {
        mockMvc.perform(get("/deliveries/commission-overview")
                        .param("start-time", "invalid-date")
                        .param("end-time", "2025-01-31T23:59:59Z"))
                .andExpect(status().isBadRequest());
    }
}