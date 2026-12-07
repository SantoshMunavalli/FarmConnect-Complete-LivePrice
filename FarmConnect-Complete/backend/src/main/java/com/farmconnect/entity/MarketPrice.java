package com.farmconnect.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name="crop_price_history")
public class MarketPrice {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="crop_name",nullable=false,length=80) private String cropName;
    @Column(name="market_name",length=160) private String marketName;
    @Column(name="market_location",length=160) private String marketLocation;
    @Column(name="price_per_kg",nullable=false,precision=12,scale=2) private BigDecimal pricePerKg;
    @Column(name="observed_on",nullable=false) private LocalDate observedOn;
    @Column(length=255) private String source;
    protected MarketPrice() {}
}