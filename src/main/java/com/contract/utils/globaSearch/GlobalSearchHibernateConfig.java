package com.contract.utils.globaSearch;


import org.hibernate.jpa.boot.spi.IntegratorProvider;
import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@Configuration
public class GlobalSearchHibernateConfig {

    @Bean
    public HibernatePropertiesCustomizer globalSearchCustomizer(
            GlobalSearchEventListener listener) {

        return (Map<String, Object> properties) -> {

            IntegratorProvider provider =
                () -> List.of(new GlobalSearchIntegrator(listener));

            properties.put(
                "hibernate.integrator_provider",
                provider
            );
        };
    }
}