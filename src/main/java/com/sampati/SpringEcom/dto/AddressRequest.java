package com.sampati.SpringEcom.dto;

import lombok.Data;

@Data
public class AddressRequest {
    private String houseNo;
    private String street;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private boolean isDefault;
}