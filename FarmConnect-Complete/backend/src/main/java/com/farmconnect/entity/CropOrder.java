package com.farmconnect.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name="orders")
public class CropOrder {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="buyer_id",nullable=false) private User buyer;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="farmer_id",nullable=false) private User farmer;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="crop_listing_id",nullable=false) private CropListing crop;
    @Column(name="quantity_kg",nullable=false,precision=12,scale=2) private BigDecimal quantityKg;
    @Column(name="price_per_kg",nullable=false,precision=12,scale=2) private BigDecimal pricePerKg;
    @Column(name="total_amount",nullable=false,precision=14,scale=2) private BigDecimal totalAmount;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private OrderStatus status=OrderStatus.PENDING;
    @Column(name="created_at",insertable=false,updatable=false) private Instant createdAt;
    @Column(name="updated_at",insertable=false,updatable=false) private Instant updatedAt;
    protected CropOrder() {}
    public CropOrder(User buyer,CropListing crop,BigDecimal qty) {
        this.buyer=buyer; this.farmer=crop.getFarmer(); this.crop=crop; this.quantityKg=qty;
        this.pricePerKg=crop.getPricePerKg(); this.totalAmount=pricePerKg.multiply(qty); this.status=OrderStatus.PENDING;
    }
    public Long getId(){return id;} public User getBuyer(){return buyer;} public User getFarmer(){return farmer;}
    public CropListing getCrop(){return crop;} public BigDecimal getQuantityKg(){return quantityKg;}
    public BigDecimal getPricePerKg(){return pricePerKg;} public BigDecimal getTotalAmount(){return totalAmount;}
    public OrderStatus getStatus(){return status;} public Instant getCreatedAt(){return createdAt;}
    public void setStatus(OrderStatus status){this.status=status;}
}