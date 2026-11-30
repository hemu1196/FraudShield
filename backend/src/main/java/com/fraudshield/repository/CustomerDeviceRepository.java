package com.fraudshield.repository;

import com.fraudshield.entity.CustomerDeviceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerDeviceRepository extends JpaRepository<CustomerDeviceEntity, Long> {
    List<CustomerDeviceEntity> findByCustomerId(String customerId);
    Optional<CustomerDeviceEntity> findByCustomerIdAndDeviceId(String customerId, String deviceId);
}
