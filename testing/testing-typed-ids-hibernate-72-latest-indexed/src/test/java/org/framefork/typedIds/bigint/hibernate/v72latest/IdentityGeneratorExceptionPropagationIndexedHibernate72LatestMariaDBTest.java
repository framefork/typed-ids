package org.framefork.typedIds.bigint.hibernate.v72latest;

import org.framefork.testing.hibernate.AbstractMariaDBIntegrationTest;
import org.framefork.typedIds.bigint.hibernate.basic.BigIntDbIdentityGeneratedUniqueTitleEntity;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * {@code GenerationType.IDENTITY} ids go through Hibernate's own identity generator, which the library does not replace.
 * This pins that a failed insert reaches the caller as Hibernate's {@link ConstraintViolationException} and is not hidden in another exception.
 */
final class IdentityGeneratorExceptionPropagationIndexedHibernate72LatestMariaDBTest extends AbstractMariaDBIntegrationTest
{

    @Override
    protected Class<?>[] entities()
    {
        return new Class<?>[]{
            BigIntDbIdentityGeneratedUniqueTitleEntity.class,
        };
    }

    @Test
    public void constraintViolationOfAnIdentityInsertReachesTheCaller()
    {
        doInJPA(em -> {
            em.persist(new BigIntDbIdentityGeneratedUniqueTitleEntity("duplicate-title"));
        });

        assertThatThrownBy(() -> doInJPA(em -> {
            em.persist(new BigIntDbIdentityGeneratedUniqueTitleEntity("duplicate-title"));
        })).isInstanceOf(ConstraintViolationException.class);
    }

}
