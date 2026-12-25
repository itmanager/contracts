package com.contract.utils.globaSearch;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(
    name = "global_search_index",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_global_search_entity",
            columnNames = {"entity_type", "entity_id"}
        )
    }
)
public class GlobalSearch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "entity_type", nullable = false, length = 500)
    private String entityType;

    @Column(name = "entity_id", nullable = false, length = 255)
    private String entityId;

    @Column(name = "search_text", nullable = false, columnDefinition = "TEXT")
    private String searchText;

    @Column(name = "display_data", nullable = false, columnDefinition = "TEXT")
    private String displayData;

    @Column(name = "indexed_at")
    private Long indexedAt;

    @PrePersist
    @PreUpdate
    public void updateTimestamp() {
        indexedAt = new Date().getTime();
    }

    public Long getId() {
        return id;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public String getSearchText() {
        return searchText;
    }

    public void setSearchText(String searchText) {
        this.searchText = searchText;
    }

    public String getDisplayData() {
        return displayData;
    }

    public void setDisplayData(String displayData) {
        this.displayData = displayData;
    }

    public Long getIndexedAt() {
        return indexedAt;
    }
}