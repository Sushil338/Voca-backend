package com.voice.Voca.Repositories;

import com.voice.Voca.Models.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(Long userId);

    List<Notification> findTop10ByUserIdAndIsReadTrueOrderByCreatedAtDesc(Long userId);
}
