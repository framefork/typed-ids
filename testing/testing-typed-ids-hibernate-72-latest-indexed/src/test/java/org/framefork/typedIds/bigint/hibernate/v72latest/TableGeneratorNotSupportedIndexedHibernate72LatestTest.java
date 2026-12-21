package org.framefork.typedIds.bigint.hibernate.v72latest;

import org.framefork.testing.hibernate.AbstractMySQLIntegrationTest;
import org.framefork.typedIds.bigint.hibernate.basic.BigIntDbTableGeneratedExplicitMappingEntity;
import org.hibernate.id.IdentifierGenerationException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * {@code GenerationType.TABLE} is not supported for typed ids: Hibernate's table generator produces only integral values, and the library replaces only
 * sequence generators. This pins how such a mapping fails: the session factory still starts, and the first persist throws.
 */
final class TableGeneratorNotSupportedIndexedHibernate72LatestTest extends AbstractMySQLIntegrationTest
{

    @Override
    protected Class<?>[] entities()
    {
        return new Class<?>[]{
            BigIntDbTableGeneratedExplicitMappingEntity.class,
        };
    }

    @Test
    public void persistOfATableGeneratedTypedIdFails()
    {
        assertThatThrownBy(() -> doInJPA(em -> {
            em.persist(new BigIntDbTableGeneratedExplicitMappingEntity("title"));
        }))
            .isInstanceOf(IdentifierGenerationException.class)
            .hasMessageContaining("Unknown integral data type for ids")
            .hasMessageContaining(BigIntDbTableGeneratedExplicitMappingEntity.Id.class.getName());
    }

}
