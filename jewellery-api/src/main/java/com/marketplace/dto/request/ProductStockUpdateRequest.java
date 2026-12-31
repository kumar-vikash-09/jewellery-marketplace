package com.marketplace.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProductStockUpdateRequest {

    @NotNull(message = "Stock quantity is required")
    @Min(value = 0, message = "stock quantity cannot be negative")
    private Integer stockQuantity;

}
