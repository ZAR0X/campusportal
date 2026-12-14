package com.placement.portal.repository;

import com.placement.portal.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByUserIdOrderByIdDesc(Long userId);
    List<Application> findByDriveIdOrderByIdAsc(Long driveId);
    boolean existsByUserIdAndDriveId(Long userId, Long driveId);
}
