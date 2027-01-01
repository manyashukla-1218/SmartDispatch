package com.manya.smartdispatch;

import jakarta.persistence.LockModeType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface RiderRepository extends JpaRepository<Rider, Long> {
    long countByStatusAndBatteryPercentGreaterThanEqual(RiderStatus status, int battery);

    // SELECT ... FOR UPDATE: other transactions wait until this one commits
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Rider> findByStatusAndBatteryPercentGreaterThanEqual(RiderStatus status, int battery);
}
