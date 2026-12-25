package com.contract.utils.globaSearch;

public class GlobalSearchDto {

    private String entityType;

    String entityId;

    String searchText;

    String displayData;

    Long indexedAt;


    public GlobalSearchDto() {
    }

    public GlobalSearchDto(String entityType, String entityId, String searchText, String displayData, Long indexedAt) {
        this.entityId = entityId;
        this.entityType = entityType;
        this.searchText = searchText;
        this.displayData = displayData;
        this.indexedAt = indexedAt;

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

    public void setIndexedAt(Long indexedAt) {
        this.indexedAt = indexedAt;
    }
}