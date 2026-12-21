package org.framefork.typedIds.uuid.hibernate.v72latest;

import jakarta.persistence.Tuple;
import org.framefork.typedIds.TypedIdsRegistry;
import org.framefork.testing.hibernate.AbstractPostgreSQLIntegrationTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

final class ObjectUuidTypeIndexedHibernate72LatestPostgreSQLTest extends AbstractPostgreSQLIntegrationTest
{

    @Override
    protected Class<?>[] entities()
    {
        return new Class<?>[]{
            UuidAppGeneratedIndexedEntity.class,
        };
    }

    @Test
    public void testIndex()
    {
        assertThat(TypedIdsRegistry.getObjectUuidClasses()).contains(UuidAppGeneratedIndexedEntity.Id.class);
    }

    @Test
    public void testSchema()
    {
        doInJPA(em -> {
            var result = (Tuple) em.createNativeQuery("SELECT * FROM INFORMATION_SCHEMA.COLUMNS WHERE table_name = :table_name AND column_name = :column_name", Tuple.class)
                .setParameter("table_name", UuidAppGeneratedIndexedEntity.TABLE_NAME)
                .setParameter("column_name", "id")
                .getSingleResult();

            assertThat(result.get("data_type", String.class)).isEqualToIgnoringCase("uuid");
        });
    }

    @Test
    public void testUsage()
    {
        Map<String, UuidAppGeneratedIndexedEntity.Id> idsByTitle = new HashMap<>();

        doInJPA(em -> {
            var articles = List.of(
                new UuidAppGeneratedIndexedEntity("one"),
                new UuidAppGeneratedIndexedEntity("two"),
                new UuidAppGeneratedIndexedEntity("three")
            );

            articles.forEach(em::persist);
            em.flush();

            articles.forEach(article -> idsByTitle.put(article.getTitle(), article.getId()));
        });

        var idOfTwo = Objects.requireNonNull(idsByTitle.get("two"), "id must not be null");

        doInJPA(em -> {
            var article = em.find(UuidAppGeneratedIndexedEntity.class, idOfTwo);
            Assertions.assertEquals("two", article.getTitle());
        });

        doInJPA(em -> {
            var article = em.createQuery("SELECT a FROM UuidAppGeneratedIndexedEntity a WHERE a.id = :id", UuidAppGeneratedIndexedEntity.class)
                .setParameter("id", idOfTwo)
                .getSingleResult();
            Assertions.assertEquals("two", article.getTitle());
        });

        doInJPA(em -> {
            var articles = em.createQuery("SELECT a FROM UuidAppGeneratedIndexedEntity a WHERE a.id IN (:ids)", UuidAppGeneratedIndexedEntity.class)
                .setParameter("ids", List.copyOf(idsByTitle.values()))
                .getResultList();
            Assertions.assertEquals(3, articles.size());
        });
    }

}
