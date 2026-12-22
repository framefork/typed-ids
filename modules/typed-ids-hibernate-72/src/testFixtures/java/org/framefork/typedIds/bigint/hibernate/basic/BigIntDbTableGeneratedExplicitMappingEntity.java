package org.framefork.typedIds.bigint.hibernate.basic;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Table;
import org.framefork.typedIds.bigint.ObjectBigIntId;
import org.framefork.typedIds.bigint.hibernate.ObjectBigIntIdType;
import org.hibernate.annotations.Type;
import org.jspecify.annotations.Nullable;

/**
 * An unsupported mapping: {@code GenerationType.TABLE} cannot generate an {@link ObjectBigIntId}, so persisting this entity fails.
 */
@Entity
@Table(name = BigIntDbTableGeneratedExplicitMappingEntity.TABLE_NAME)
public class BigIntDbTableGeneratedExplicitMappingEntity
{

    public static final String TABLE_NAME = "bigint_db_table_generated_explicit_mapping";

    @jakarta.persistence.Id
    @GeneratedValue(strategy = GenerationType.TABLE)
    @Column(nullable = false)
    @Type(ObjectBigIntIdType.class)
    @Nullable
    private Id id;

    @Column(nullable = false)
    private String title;

    public BigIntDbTableGeneratedExplicitMappingEntity(final String title)
    {
        this.title = title;
    }

    @SuppressWarnings("NullAway")
    protected BigIntDbTableGeneratedExplicitMappingEntity()
    {
    }

    @Nullable
    public Id getId()
    {
        return id;
    }

    public String getTitle()
    {
        return title;
    }

    public static final class Id extends ObjectBigIntId<Id>
    {

        private Id(final long inner)
        {
            super(inner);
        }

        public static Id random()
        {
            return ObjectBigIntId.randomBigInt(Id::new);
        }

        public static Id from(final String value)
        {
            return ObjectBigIntId.fromString(Id::new, value);
        }

        public static Id from(final long value)
        {
            return ObjectBigIntId.fromLong(Id::new, value);
        }

    }

}
