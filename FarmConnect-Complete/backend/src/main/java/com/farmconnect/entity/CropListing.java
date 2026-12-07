package com.farmconnect.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name="crop_listings")
public class CropListing {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="farmer_id", nullable=false) private User farmer;
    @Column(name="crop_name", nullable=false, length=80) private String cropName;
    @Column(name="quantity_kg", nullable=false, precision=12, scale=2) private BigDecimal quantityKg;
    @Column(nullable=false, length=1) private String quality;
    @Column(nullable=false, length=160) private String location;
    @Column(name="price_per_kg", nullable=false, precision=12, scale=2) private BigDecimal pricePerKg;
    @Column(nullable=false) private boolean available=true;
    @Column(name="created_at", insertable=false, updatable=false) private Instant createdAt;
    @Column(name="updated_at", insertable=false, updatable=false) private Instant updatedAt;
    protected CropListing() {}
    public CropListing(User farmer,String cropName,BigDecimal quantityKg,String quality,String location,BigDecimal pricePerKg) {
        this.farmer=farmer; this.cropName=cropName; this.quantityKg=quantityKg; this.quality=quality;
        this.location=location; this.pricePerKg=pricePerKg; this.available=true;
    }
    public Long getId(){return id;} public User getFarmer(){return farmer;} public String getCropName(){return cropName;}
    public BigDecimal getQuantityKg(){return quantityKg;} public String getQuality(){return quality;}
    public String getLocation(){return location;} public BigDecimal getPricePerKg(){return pricePerKg;}
    public boolean isAvailable(){return available;} public Instant getCreatedAt(){return createdAt;}
    public void update(String name,BigDecimal qty,String grade,String loc,BigDecimal price) {
        cropName=name; quantityKg=qty; quality=grade; location=loc; pricePerKg=price; available=qty.signum()>0;
    }
    public void reduceQuantity(BigDecimal qty) {
        quantityKg=quantityKg.subtract(qty);
        if(quantityKg.signum()<=0){ quantityKg=BigDecimal.ZERO; available=false; }
    }
    public void restoreQuantity(BigDecimal qty) {
        quantityKg=quantityKg.add(qty);
        if(quantityKg.signum()>0) available=true;
    }
}