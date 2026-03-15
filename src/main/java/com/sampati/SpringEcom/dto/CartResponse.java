package com.sampati.SpringEcom.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartResponse {

    private Long cartId;
    private BigDecimal totalPrice;
    private List<Item> items;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Item {

        private Long itemId;
        private int quantity;
        private BigDecimal price;

        private int productId;        // ✅ Keeping as int (matches Product.id)
        private String productName;

        private String imageUrl;      // ✅ NEW
        private String category;      // ✅ NEW
    }
}
