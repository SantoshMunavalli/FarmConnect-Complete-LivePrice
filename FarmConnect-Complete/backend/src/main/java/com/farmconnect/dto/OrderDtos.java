package com.farmconnect.dto;
import com.farmconnect.entity.OrderStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
public final class OrderDtos {
    private OrderDtos() {}
    public record CreateOrderRequest(@NotNull Long cropId,@NotNull @DecimalMin("0.01") BigDecimal quantityKg) {}
    public record StatusRequest(@NotNull OrderStatus status) {}
    public record OrderResponse(Long id,Long buyerId,String buyerName,Long farmerId,String farmerName,
      Long cropId,String cropName,BigDecimal quantityKg,BigDecimal pricePerKg,BigDecimal totalAmount,
      OrderStatus status,Instant createdAt) {}
}