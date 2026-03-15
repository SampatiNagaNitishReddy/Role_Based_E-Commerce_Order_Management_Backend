package com.sampati.SpringEcom.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponseDTO {

    private Long orderId;
    private BigDecimal totalAmount;
    private Instant createdAt;
    private String status;

    // shipping snapshot
    private String houseNo;
    private String street;
    private String city;
    private String state;
    private String country;
    private String postalCode;

    private List<OrderItemResponseDTO> items;
}