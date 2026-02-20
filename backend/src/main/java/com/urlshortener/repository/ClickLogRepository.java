package com.urlshortener.repository;
import com.urlshortener.entity.ClickLog;
import com.urlshortener.entity.UrlMapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface ClickLogRepository extends JpaRepository<ClickLog, Long> {
    List<ClickLog> findByUrlMappingOrderByClickedAtDesc(UrlMapping urlMapping);
    Page<ClickLog> findByUrlMapping(UrlMapping urlMapping, Pageable pageable);
    long countByUrlMapping(UrlMapping urlMapping);
}
