package com.sampati.SpringEcom.dto;

import lombok.Data;

@Data
public class CreateOrderRequest {
    // optionally let user pick one of addresses by id, or supply fresh shipping details
    private Long addressId; // optional
    // OR fields below (optional)
    private String houseNo;
    private String street;
    private String city;
    private String state;
    private String country;
    private String postalCode;
}