package com.sampati.SpringEcom.dto;

import lombok.Data;
import org.springframework.stereotype.Repository;

@Repository
@Data
public class UpdateCartRequest {
    private int quantity;
}