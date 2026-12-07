package com.farmconnect.repository;
import com.farmconnect.entity.CropListing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.List;
public interface CropRepository extends JpaRepository<CropListing,Long> {
    List<CropListing> findByAvailableTrue();
    List<CropListing> findByFarmerId(Long farmerId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CropListing c where c.id = :id")
    Optional<CropListing> findByIdForUpdate(@Param("id") Long id);
}