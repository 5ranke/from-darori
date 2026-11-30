package com.daroring.fromdarori.domain.notice.repository;

import com.daroring.fromdarori.domain.notice.entity.Notice;
import com.daroring.fromdarori.domain.notice.entity.NoticeCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface NoticeRepository extends JpaRepository<Notice, UUID> {
    @Query("""
             SELECT n
             FROM Notice n
             WHERE (:category IS NULL OR n.category = :category)
            """)
    Page<Notice> findAllByCategory(
            @Param("category") NoticeCategory category,
            Pageable pageable
    );

    @Query("""
            SELECT n
            FROM Notice n
            WHERE (:category IS NULL OR n.category =:category)
            AND (
                  lower(n.title) LIKE lower(concat('%', :keyword, '%'))
                  OR lower(n.body) LIKE lower(concat('%', :keyword, '%'))
                )
            """)
    Page<Notice> searchByKeyword(
            @Param("category") NoticeCategory category,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}
