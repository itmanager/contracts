package com.contract.utils.globaSearch;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GlobalSearchRepository
        extends JpaRepository<GlobalSearch, Long> {

    @Query(
            value = "SELECT g FROM GlobalSearch g " +
                    "WHERE LOWER(g.entityType) LIKE LOWER(:entityType) " +
                    "AND LOWER(g.searchText) LIKE LOWER(:keyword)",
            countQuery = "SELECT COUNT(g) FROM GlobalSearch g " +
                    "WHERE LOWER(g.entityType) LIKE LOWER(:entityType) " +
                    "AND LOWER(g.searchText) LIKE LOWER(:keyword)"
    )
    Page<GlobalSearch> searchByEntityTypeAndKeyword(
            @Param("entityType") String entityType,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}