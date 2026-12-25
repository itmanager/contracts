
package com.contract.utils.globaSearch;

import org.springframework.stereotype.Component;

@Component
public class GlobalSearchMapper {

    public GlobalSearchDto toDto(GlobalSearch entity) {

        if (entity == null) {
            return null;
        }

        GlobalSearchDto dto = new GlobalSearchDto();

        dto.setEntityType(entity.getEntityType());
        dto.setEntityId(entity.getEntityId());
        dto.setSearchText(entity.getSearchText());
        dto.setDisplayData(entity.getDisplayData());
        dto.setIndexedAt(entity.getIndexedAt());

        return dto;
    }

    public GlobalSearch toEntity(GlobalSearchDto dto) {

        if (dto == null) {
            return null;
        }

        GlobalSearch entity = new GlobalSearch();

        entity.setEntityType(dto.getEntityType());
        entity.setEntityId(dto.getEntityId());
        entity.setSearchText(dto.getSearchText());
        entity.setDisplayData(dto.getDisplayData());

        return entity;
    }
}
