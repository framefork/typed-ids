package org.framefork.typedIds.uuid.hibernate.v72latest;

import jakarta.persistence.Tuple;
import org.framefork.testing.hibernate.AbstractMariaDBIntegrationTest;
import org.framefork.testing.hibernate.database.MariaDBTestDatabase;
import org.framefork.testing.hibernate.database.TestDatabase;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * MariaDB before 10.7 has no uuid column type. 10.6 is the oldest version that Hibernate supports.
 */
final class ObjectUuidTypeIndexedHibernate72LatestMariaDB106Test extends AbstractMariaDBIntegrationTest
{

    @Override
    protected TestDatabase database()
    {
        return MariaDBTestDatabase.shared("mariadb:10.6");
    }

    @Override
    protected Class<?>[] entities()
    {
        return new Class<?>[]{
            UuidAppGeneratedIndexedEntity.class,
        };
    }

    @Test
    public void testSchema()
    {
        doInJPA(em -> {
            var result = (Tuple) em.createNativeQuery("SELECT * FROM INFORMATION_SCHEMA.COLUMNS WHERE table_name = :table_name AND column_name = :column_name", Tuple.class)
                .setParameter("table_name", UuidAppGeneratedIndexedEntity.TABLE_NAME)
                .setParameter("column_name", "id")
                .getSingleResult();

            assertThat(result.get("data_type", String.class)).isEqualToIgnoringCase("binary");
            assertThat(result.get("column_type", String.class)).isEqualToIgnoringCase("binary(16)");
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
