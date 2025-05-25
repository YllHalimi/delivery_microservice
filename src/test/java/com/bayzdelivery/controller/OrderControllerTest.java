package com.bayzdelivery.controller;

import com.bayzdelivery.model.Order;
import com.bayzdelivery.model.dto.OrderRequest;
import com.bayzdelivery.model.enums.OrderStatus;
import com.bayzdelivery.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testCreateOrder() throws Exception {
        OrderRequest orderRequest = new OrderRequest();
        orderRequest.setCustomerId(1L);
        orderRequest.setName("Burger");
        orderRequest.setPrice(15.99); // price as Double

        Order createdOrder = new Order();
        createdOrder.setId(1L);
        createdOrder.setName("Burger");
        createdOrder.setPrice(15.99); // Double
        createdOrder.setOrderStatus(OrderStatus.CREATED);

        Mockito.when(orderService.createOrder(1L, "Burger", 15.99))
                .thenReturn(createdOrder);

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdOrder.getId()))
                .andExpect(jsonPath("$.name").value("Burger"))
                .andExpect(jsonPath("$.price").value(15.99))
                .andExpect(jsonPath("$.orderStatus").value("CREATED"));
    }

    @Test
    public void testGetOrdersByStatus_withValidStatus() throws Exception {
        Order order = new Order();
        order.setId(1L);
        order.setName("Pizza");
        order.setPrice(9.99);
        order.setOrderStatus(OrderStatus.CREATED);

        Page<Order> page = new PageImpl<>(List.of(order));

        Mockito.when(orderService.getOrdersByStatus(OrderStatus.CREATED, PageRequest.of(0, 20)))
                .thenReturn(page);

        mockMvc.perform(get("/orders")
                        .param("status", "CREATED")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Pizza"))
                .andExpect(jsonPath("$.content[0].price").value(9.99));
    }

    @Test
    public void testGetOrdersByStatus_withInvalidStatus() throws Exception {
        mockMvc.perform(get("/orders")
                        .param("status", "INVALID"))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testGetOrdersByStatus_withBlankStatus() throws Exception {
        Order order = new Order();
        order.setId(2L);
        order.setName("Sushi");
        order.setPrice(10.99);
        order.setOrderStatus(OrderStatus.N_A);

        Page<Order> page = new PageImpl<>(List.of(order));

        Mockito.when(orderService.getOrdersByStatus(OrderStatus.N_A, PageRequest.of(0, 20)))
                .thenReturn(page);

        mockMvc.perform(get("/orders")
                        .param("status", "  ")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Sushi"))
                .andExpect(jsonPath("$.content[0].price").value(10.99));
    }
}
