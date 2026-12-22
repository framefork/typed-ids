package org.framefork.typedIds.swagger3;

import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverter;
import io.swagger.v3.core.converter.ModelConverterContext;
import io.swagger.v3.core.converter.ModelConverterContextImpl;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import org.framefork.typedIds.TypedId;
import org.framefork.typedIds.bigint.ObjectBigIntId;
import org.framefork.typedIds.uuid.ObjectUuid;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;
import tools.jackson.databind.JavaType;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

@SuppressWarnings("rawtypes")
@ApiStatus.Internal
public final class TypedIdsSchemaUtils
{

    public static final int UUID_LENGTH = 36;

    private static final String NULL_TYPE = "null";

    private final static ConcurrentHashMap<Class<?>, Schema> DEFAULT_SCHEMAS = new ConcurrentHashMap<>();

    private TypedIdsSchemaUtils()
    {
    }

    public static Schema createSchema(final Class<?> rawClass)
    {
        if (ObjectUuid.class.isAssignableFrom(rawClass)) {
            return createUuidSchema(rawClass);

        } else if (ObjectBigIntId.class.isAssignableFrom(rawClass)) {
            return createBigIntSchema(rawClass);
        }

        throw new IllegalArgumentException("Given class is not a subtype of %s, %s was given".formatted(TypedId.class, rawClass));
    }

    public static Schema createUuidSchema(final Class<?> rawClass)
    {
        // Map UUID-based typed IDs to primitive string:uuid in OpenAPI
        var result = new StringSchema()
            .format("uuid")
            .minLength(UUID_LENGTH)
            .maxLength(UUID_LENGTH);

        return applyDefaultSchema(result, getDefaultSchema(rawClass));
    }

    public static Schema createBigIntSchema(final Class<?> rawClass)
    {
        // Map bigint-based typed IDs to primitive integer:int64 in OpenAPI
        var result = new IntegerSchema()
            .format("int64");

        return applyDefaultSchema(result, getDefaultSchema(rawClass));
    }

    /**
     * Makes the schema of a typed id nullable where swagger-core would make the schema of a {@link UUID} or {@link Long} in the same place nullable.
     * <p>
     * swagger-core decides that inside its {@link io.swagger.v3.core.jackson.ModelResolver}, which never sees a typed id, and which writes nullability differently
     * for OpenAPI 3.0 and 3.1. So this resolves the raw type with the same annotations and copies the nullability from the result.
     */
    static void applyNullability(final Schema result, final Class<?> rawClass, final AnnotatedType type, final ModelConverterContext context)
    {
        var annotations = type.getCtxAnnotations();
        if (annotations == null || annotations.length == 0) {
            return;
        }

        // a context of its own, because @Schema(implementation = ...) could otherwise add models to the document
        var rawTypeSchema = new ModelConverterContextImpl(withoutTypedIds(context.getConverters())).resolve(
            new AnnotatedType()
                .type(rawTypeOf(rawClass))
                .ctxAnnotations(annotations)
                .schemaProperty(type.isSchemaProperty())
                .skipSchemaName(true)
        );
        if (rawTypeSchema == null) {
            return;
        }

        if (rawTypeSchema.getNullable() != null) {
            result.setNullable(rawTypeSchema.getNullable());
        }
        if (rawTypeSchema.getTypes() != null && rawTypeSchema.getTypes().contains(NULL_TYPE)) {
            result.addType(result.getType());
            result.addType(NULL_TYPE);
        }
    }

    private static Class<?> rawTypeOf(final Class<?> rawClass)
    {
        return ObjectUuid.class.isAssignableFrom(rawClass) ? UUID.class : Long.class;
    }

    private static Schema applyDefaultSchema(final Schema result, final Schema defaultSchema)
    {
        Optional.ofNullable(defaultSchema.getName())
            .filter(Predicate.not(String::isBlank))
            .ifPresent(result::setName);
        Optional.ofNullable(defaultSchema.getDescription())
            .filter(Predicate.not(String::isBlank))
            .ifPresent(result::setDescription);
        return result;
    }

    public static Schema getDefaultSchema(final Class<?> rawClass)
    {
        return DEFAULT_SCHEMAS.computeIfAbsent(rawClass, TypedIdsSchemaUtils::computeDefaultSchema);
    }

    private static Schema computeDefaultSchema(final Class<?> rawClass)
    {
        var converterContext = getModelConverterContext();
        var schema = converterContext.resolve(
            new AnnotatedType()
                .type(rawClass)
                .resolveAsRef(false)
        );

        var schemaAnnotation = rawClass.getDeclaredAnnotation(io.swagger.v3.oas.annotations.media.Schema.class);
        var declaredName = Optional.ofNullable(schemaAnnotation).map(io.swagger.v3.oas.annotations.media.Schema::name).filter(Predicate.not(String::isBlank)).isPresent();
        if (!declaredName) {
            schema.setName(getAutomaticSchemaNameForClass(rawClass));

        } else {
            if (schema.getName() == null || schema.getName().isBlank()) {
                schema.setName(getAutomaticSchemaNameForClass(rawClass));
            }
        }

        if (schema.getDescription() == null || schema.getDescription().isBlank()) {
            schema.setDescription("ID of type " + schema.getName());
        }

        return schema;
    }

    @Nullable
    public static Class<?> rawClassOf(final Type type)
    {
        // swagger-core 3.x resolves types through Jackson 3 and hands the converter a tools.jackson JavaType
        if (type instanceof JavaType javaType) {
            return javaType.getRawClass();
        }
        if (type instanceof Class<?> c) {
            return c;
        }
        if (type instanceof ParameterizedType p) {
            final Type raw = p.getRawType();
            if (raw instanceof Class<?> c) {
                return c;
            }
        }
        return null;
    }

    private static ModelConverterContext getModelConverterContext()
    {
        return new ModelConverterContextImpl(withoutTypedIds(ModelConverters.getInstance().getConverters().iterator()));
    }

    private static List<ModelConverter> withoutTypedIds(final Iterator<ModelConverter> converters)
    {
        var result = new ArrayList<ModelConverter>();
        converters.forEachRemaining(converter -> {
            if (!(converter instanceof TypedIdsModelConverter)) {
                result.add(converter);
            }
        });
        return result;
    }

    /**
     * this automatically fixes names of `User.Id` which would otherwise become `Id` but we want it to be `UserId`
     */
    private static String getAutomaticSchemaNameForClass(final Class<?> clazz)
    {
        final Class<?> enclosing = clazz.getEnclosingClass();
        if (enclosing == null) {
            return clazz.getSimpleName();
        }
        final String outer = getAutomaticSchemaNameForClass(enclosing);
        final String inner = clazz.getSimpleName();
        return outer + "_" + inner;
    }

}
