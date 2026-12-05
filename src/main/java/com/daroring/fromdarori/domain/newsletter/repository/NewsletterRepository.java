package com.daroring.fromdarori.domain.newsletter.repository;

import com.daroring.fromdarori.domain.newsletter.entity.Newsletter;
import com.daroring.fromdarori.domain.newsletter.entity.NewsletterStatus;
import jakarta.persistence.LockModeType;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface NewsletterRepository extends JpaRepository<Newsletter, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select n from Newsletter n where n.id = :id")
    Optional<Newsletter> findByIdForUpdate(UUID id);

    boolean existsByScheduledAt(OffsetDateTime scheduledAt);

    @Query("""
            select n.id from Newsletter n
            where n.status = :status and n.scheduledAt <= :now
            order by n.scheduledAt, n.id
            """)
    List<UUID> findDueNewsletterIds(NewsletterStatus status, OffsetDateTime now);

    @Modifying
    @Query("""
            update Newsletter n set n.status = PUBLISHED, n.publishedAt = :now, n.updatedAt = :now
            where n.status = SENDING and not exists (
                select d.id from NewsletterDelivery d
                where d.newsletter = n and (d.attemptCount = 0 and d.status = PENDING or d.status = SENDING)
            )
            and (:recipient is null or exists (
                select d.id from NewsletterDelivery d
                where d.newsletter = n and d.subscriber.email = :recipient
            ))
            """)
    int publishAfterFirstAttempts(OffsetDateTime now, String recipient);

    @Query(value = """
            select n.id as newsletterId, n.title as title, n.status as status, n.createdAt as createdAt,
                   case when n.status = :published and n.publishedAt is not null then
                       (select count(previous.id) from Newsletter previous
                        where previous.status = :published
                          and (previous.publishedAt < n.publishedAt
                               or (previous.publishedAt = n.publishedAt and previous.id <= n.id)))
                   else null end as issueNumber
            from Newsletter n
            where (:status is null or n.status = :status)
            order by n.createdAt desc, n.id desc
            """, countQuery = "select count(n) from Newsletter n where (:status is null or n.status = :status)")
    Page<AdminNewsletterRow> findAdminNewsletterPage(NewsletterStatus status, NewsletterStatus published, Pageable pageable);

    interface AdminNewsletterRow {
        UUID getNewsletterId();
        Long getIssueNumber();
        String getTitle();
        NewsletterStatus getStatus();
        OffsetDateTime getCreatedAt();
    }

    List<Newsletter> findTop3ByStatusAndPublishedAtIsNotNullOrderByPublishedAtDescIdDesc(NewsletterStatus status);

    Optional<Newsletter> findFirstByStatusAndPublishedAtIsNotNullOrderByPublishedAtDescIdDesc(NewsletterStatus status);

    Optional<Newsletter> findByIdAndStatusAndPublishedAtIsNotNull(UUID id, NewsletterStatus status);

    @Query(value = """
            select n.*
            from newsletter n
            where n.status = 'PUBLISHED' and n.published_at >= :start and n.published_at < :end
            order by n.published_at desc, n.id desc
            limit :limit offset :offset
            """, nativeQuery = true)
    List<Newsletter> findPublishedInRange(OffsetDateTime start, OffsetDateTime end, int limit, long offset);

    @Query(value = """
            select distinct cast(extract(year from timezone(:issueZone, published_at)) as integer) as issue_year
            from newsletter
            where status = 'PUBLISHED' and published_at is not null
            order by issue_year desc
            """, nativeQuery = true)
    List<Integer> findPublishedIssueYears(String issueZone);

    @Query(value = """
            select n.*
            from newsletter n
            where n.status = 'PUBLISHED' and n.published_at >= :start and n.published_at < :end
                and (lower(n.title) LIKE lower(concat('%', :keyword, '%'))
                    or lower(n.summary) LIKE lower(concat('%', :keyword, '%')))
            order by n.published_at desc, n.id desc
            limit :limit offset :offset
            """, nativeQuery = true)
    List<Newsletter> findPublishedByKeyword(OffsetDateTime start, OffsetDateTime end, String keyword, int limit, long offset);
}
