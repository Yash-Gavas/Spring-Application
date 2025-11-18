package com.booking.repository;

import com.booking.entity.SearchHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {
    List<SearchHistory> findByUserIdOrderBySearchedAtDesc(Long userId);
    
    @Query("SELECT DISTINCT s.destination FROM SearchHistory s WHERE s.user.id = :userId ORDER BY s.searchedAt DESC")
    List<String> findTopDestinationsByUserId(Long userId);
    
    @Query("SELECT DISTINCT s.propertyType FROM SearchHistory s WHERE s.user.id = :userId AND s.propertyType IS NOT NULL")
    List<String> findPreferredPropertyTypesByUserId(Long userId);
}
