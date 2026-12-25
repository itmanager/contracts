
package com.contract.utils.globaSearch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GlobalSearchService {

    private final GlobalSearchRepository globalSearchRepository;
    private final GlobalSearchMapper globalSearchMapper;

    private final Logger log = LoggerFactory.getLogger(GlobalSearchService.class);

    public GlobalSearchService(
            GlobalSearchRepository repository, GlobalSearchMapper globalSearchMapper) {
        this.globalSearchRepository = repository;
        this.globalSearchMapper = globalSearchMapper;
    }

    @Transactional(readOnly = true)
    public Page<GlobalSearchDto> searchByEntityThypeAndKeyWord(String entityType, String query, Pageable pageable) {
        log.debug("Request to get GlobalSearchResult by query and entityType : {}", entityType, query);

        entityType = "%" + entityType.trim() + "%";

        query =normalize(query);

        query  = "%" + query.trim() + "%";



        return globalSearchRepository.searchByEntityTypeAndKeyword(entityType, query, pageable)
                .map(globalSearchMapper::toDto);
    }

        public  String normalize(String text) {

            if (text == null) {
                return "";
            }

            return text
                    .replace('ي', 'ی')
                    .replace('ك', 'ک')
                    .replace('ى', 'ی')
                    .replace('\u0640', ' ')
                    .replace('\u200C', ' ')
                    .replaceAll("[\\u064B-\\u065F\\u0670]", "")
                    .replaceAll("\\s+", " ")
                    .trim()
                    .toLowerCase();
        }

}
