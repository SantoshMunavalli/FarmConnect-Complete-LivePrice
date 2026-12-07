package com.farmconnect.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

public final class CropDtos {
    private CropDtos() {}
    public record CropRequest(@NotBlank @Size(max=80) String cropName,
      @NotNull @DecimalMin("0.01") BigDecimal quantityKg,
      @NotBlank @Pattern(regexp="A|B|C") String quality,
      @NotBlank @Size(max=160) String location,
      @NotNull @DecimalMin("0.01") BigDecimal pricePerKg) {}
    public record CropResponse(Long id, Long farmerId, String farmerName, String cropName,
      BigDecimal quantityKg, String quality, String location, BigDecimal pricePerKg,
      boolean available, Instant createdAt) {}
}