package com.urlshortener.repository;
import com.urlshortener.entity.ClickEvent;
import com.urlshortener.entity.UrlMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface ClickEventRepository extends JpaRepository<ClickEvent, Long> {
    List<ClickEvent> findTop10ByUrlMappingOrderByClickedAtDesc(UrlMapping urlMapping);
    long countByUrlMapping(UrlMapping urlMapping);
}
