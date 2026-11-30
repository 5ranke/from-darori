package com.daroring.fromdarori.domain.notice.repository;

import com.daroring.fromdarori.domain.notice.entity.Notice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AdminNoticeRepository extends JpaRepository<Notice, UUID> {
}
