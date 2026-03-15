package com.sampati.SpringEcom.dto;

import lombok.Data;

@Data
public class AddToCartRequest {
    private int productId;
    private int quantity;
}
