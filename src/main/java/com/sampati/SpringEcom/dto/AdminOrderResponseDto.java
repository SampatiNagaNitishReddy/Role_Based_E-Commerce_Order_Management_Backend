package com.sampati.SpringEcom.dto;

import lombok.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AdminOrderResponseDto {

    private Long orderId;
    private String userId;
    private String userName;
    private String userEmail;
    private String userPhone;

    private OrderResponseDTO order; // 👈 reuse existing dto
}
