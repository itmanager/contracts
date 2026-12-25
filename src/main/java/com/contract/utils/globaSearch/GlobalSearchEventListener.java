
package com.contract.utils.globaSearch;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.event.spi.*;
import org.hibernate.persister.entity.EntityPersister;
import org.hibernate.type.Type;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.sql.PreparedStatement;
import java.time.temporal.TemporalAccessor;
import java.util.*;

@Component
public class GlobalSearchEventListener implements
        PostInsertEventListener,
        PostUpdateEventListener,
        PostDeleteEventListener {

    private final ObjectMapper objectMapper;

    private static final Set<String> EXCLUDED_FIELDS =
            new HashSet<String>(Arrays.asList(
                    "password",
                    "passwd",
                    "token",
                    "secret",
                    "credentials",
                    "salt",
                    "privatekey",
                    "accesskey",
                    "refreshtoken"
            ));

    public GlobalSearchEventListener(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void onPostInsert(PostInsertEvent event) {

        indexEntity(
                event.getPersister(),
                event.getId(),
                event.getState(),
                event.getSession()
        );
    }

    @Override
    public void onPostUpdate(PostUpdateEvent event) {

        indexEntity(
                event.getPersister(),
                event.getId(),
                event.getState(),
                event.getSession()
        );
    }

    @Override
    public void onPostDelete(PostDeleteEvent event) {

        deleteIndex(
                event.getPersister(),
                event.getId(),
                event.getSession()
        );
    }

    private void indexEntity(
            EntityPersister persister,
            Object id,
            Object[] state,
            SharedSessionContractImplementor session) {

        Class<?> entityClass = persister.getMappedClass();

        if (entityClass.equals(GlobalSearch.class)) {
            return;
        }

        String entityType = persister.getEntityName();
        String entityId = String.valueOf(id);

        Map<String, Object> displayMap =
                new LinkedHashMap<String, Object>();

        displayMap.put("id", entityId);
        displayMap.put("entityType", entityType);

        StringBuilder searchText = new StringBuilder();
        searchText.append(entityType).append(" ");

        String[] propertyNames = persister.getPropertyNames();
        Type[] propertyTypes = persister.getPropertyTypes();

        if (state == null) {
            return;
        }

        for (int i = 0; i < propertyNames.length; i++) {

            String propertyName = propertyNames[i];

            if (i >= state.length) {
                continue;
            }

            if (isExcluded(propertyName, entityClass)) {
                continue;
            }

            Type propertyType = propertyTypes[i];

            if (propertyType.isAssociationType()
                    || propertyType.isCollectionType()
                    || propertyType.isComponentType()) {
                continue;
            }

            Object value = state[i];

            if (!isSupportedValue(value)) {
                continue;
            }

            Object normalizedValue = normalizeValue(value);

            if (normalizedValue == null) {
                continue;
            }

            displayMap.put(propertyName, normalizedValue);

            searchText
                    .append(propertyName)
                    .append(" ")
                    .append(normalizedValue)
                    .append(" ");
        }

        try {

            final String json =
                    objectMapper.writeValueAsString(displayMap);

            final String finalSearchText = searchText.toString();

            final long indexedAt = System.currentTimeMillis();

            session.doWork(connection -> {

                String sql =
                        "INSERT INTO global_search_index " +
                                "(entity_type, entity_id, search_text, display_data, indexed_at) " +
                                "VALUES (?, ?, ?, ?, ?) " +

                                "ON CONFLICT (entity_type, entity_id) " +

                                "DO UPDATE SET " +
                                "search_text = EXCLUDED.search_text, " +
                                "display_data = EXCLUDED.display_data, " +
                                "indexed_at = EXCLUDED.indexed_at";

                try (PreparedStatement statement =
                             connection.prepareStatement(sql)) {

                    statement.setString(1, entityType);
                    statement.setString(2, entityId);
                    statement.setString(3, finalSearchText);
                    statement.setString(4, json);
                    statement.setLong(5, indexedAt);

                    statement.executeUpdate();
                }
            });

        } catch (Exception ex) {

            throw new RuntimeException(
                    "خطا در ذخیره اطلاعات Global Search برای موجودیت: "
                            + entityType + " با شناسه: " + entityId,
                    ex
            );
        }
    }

    private void deleteIndex(
            EntityPersister persister,
            Object id,
            SharedSessionContractImplementor session) {

        Class<?> entityClass = persister.getMappedClass();

        if (entityClass.equals(GlobalSearch.class)) {
            return;
        }

        final String entityType = persister.getEntityName();
        final String entityId = String.valueOf(id);

        session.doWork(connection -> {

            String sql =
                    "DELETE FROM global_search_index " +
                            "WHERE entity_type = ? AND entity_id = ?";

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, entityType);
                statement.setString(2, entityId);

                statement.executeUpdate();
            }
        });
    }

    private boolean isExcluded(
            String propertyName,
            Class<?> entityClass) {

        String normalizedName =
                propertyName.replace("_", "")
                        .toLowerCase(Locale.ROOT);

        if (EXCLUDED_FIELDS.contains(normalizedName)) {
            return true;
        }

        Class<?> current = entityClass;

        while (current != null && current != Object.class) {

            try {

                Field field =
                        current.getDeclaredField(propertyName);

                if (field.isAnnotationPresent(
                        GlobalSearchIgnore.class)) {
                    return true;
                }

            } catch (NoSuchFieldException ignored) {
                // جستجو در کلاس والد
            }

            current = current.getSuperclass();
        }

        return false;
    }

    private boolean isSupportedValue(Object value) {

        if (value == null) {
            return false;
        }

        return value instanceof String
                || value instanceof Number
                || value instanceof Boolean
                || value instanceof Character
                || value instanceof UUID
                || value instanceof Enum
                || value instanceof Date
                || value instanceof TemporalAccessor;
    }

    private Object normalizeValue(Object value) {

        if (value instanceof Enum) {
            return ((Enum<?>) value).name();
        }

        if (value instanceof Character) {
            return value.toString();
        }

        if (value instanceof UUID) {
            return value.toString();
        }

        if (value instanceof Number
                || value instanceof Boolean
                || value instanceof String) {
            return value;
        }

        // java.sql.Date باید قبل از java.util.Date بررسی شود.
        if (value instanceof java.sql.Date) {
            return ((java.sql.Date) value)
                    .toLocalDate()
                    .toString();
        }

        if (value instanceof java.sql.Time) {
            return ((java.sql.Time) value)
                    .toLocalTime()
                    .toString();
        }

        if (value instanceof java.sql.Timestamp) {
            return ((java.sql.Timestamp) value)
                    .toLocalDateTime()
                    .toString();
        }

        if (value instanceof Date) {
            return ((Date) value)
                    .toInstant()
                    .toString();
        }

        if (value instanceof TemporalAccessor) {
            return value.toString();
        }

        return null;
    }

    @Override
    public boolean requiresPostCommitHanding(EntityPersister persister) {
        return false;
    }

    @Override
    public boolean requiresPostCommitHandling(
            EntityPersister persister) {

        return false;
    }
}
