package com.farmconnect.repository;
import com.farmconnect.entity.CropOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface OrderRepository extends JpaRepository<CropOrder,Long> {
    List<CropOrder> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);
    List<CropOrder> findByFarmerIdOrderByCreatedAtDesc(Long farmerId);
}