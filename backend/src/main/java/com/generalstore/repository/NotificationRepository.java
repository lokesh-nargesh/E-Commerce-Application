package com.generalstore.repository;

import com.generalstore.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserIdOrderByCreatedDateDesc(Long userId);
    List<Notification> findByUserIdAndReadStatusFalseOrderByCreatedDateDesc(Long userId);
    long countByUserIdAndReadStatusFalse(Long userId);
}
