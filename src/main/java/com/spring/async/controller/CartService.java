package com.spring.async.controller;

import com.spring.async.exception.OrderProcessingException;
import com.spring.async.model.OrderRequest;
import com.spring.async.model.OrderResponse;
import com.spring.async.services.OrderProcessService;
import com.spring.async.services.subservice.NotificationService;
import com.spring.async.services.subservice.OrderFulfilmentService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("order")
@RequiredArgsConstructor
@Slf4j
public class CartService {

    private final OrderProcessService orderProcessService;
    private final NotificationService notificationService;
    private final OrderFulfilmentService orderFulfilmentService;

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE,consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Card Order Process API - Calls Oder Processing API in Sync and Notification and Order Fulfillment API in Async Mode"
    )
    public ResponseEntity<OrderResponse> processOrder(@RequestBody OrderRequest orderRequest)  {
        log.debug("CurrentThread Name {}", Thread.currentThread().toString());
        try{
            MDC.put("orderId", orderRequest.getOrderId() + "-" + UUID.randomUUID().toString());
            Optional<OrderRequest> updatedOrderStatus = orderProcessService.processOrder(orderRequest);
            if (updatedOrderStatus.isPresent()) {
                notificationService.notificationService(orderRequest);
                orderFulfilmentService.orderFulfilmentService(orderRequest);
                OrderResponse orderResponse= OrderResponse.builder()
                        .orderConfirmationId(updatedOrderStatus.get().getPaymentConfirmationId())
                        .orderId(orderRequest.getOrderId())
                        .message("Processed Successfully").build();
                return ResponseEntity.ok().body(orderResponse);
            }
            else
            {
                throw new OrderProcessingException("Error while processing order ",orderRequest.getOrderId());
            }
        }finally {
            MDC.clear();
        }
    }


}
