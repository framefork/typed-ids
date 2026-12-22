package org.framefork.typedIds.springdoc321;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.framefork.typedIds.springdoc321.bigint.BigIntAppGeneratedExplicitMappingEntity;
import org.framefork.typedIds.springdoc321.bigint.BigIntAppGeneratedExplicitMappingEntityId;
import org.framefork.typedIds.springdoc321.uuid.UuidAppGeneratedExplicitMappingEntity;
import org.framefork.typedIds.springdoc321.uuid.UuidAppGeneratedExplicitMappingEntityId;
import org.jspecify.annotations.Nullable;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "ids", description = "Operations related to IDs")
public class DummyController
{

    @Operation(summary = "List sample data with BigInt IDs", description = "List sample data with BigInt IDs")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "OK", content = {
            @Content(mediaType = "application/json", schema = @Schema(implementation = IntsResponse.class))
        })
    })
    @GetMapping("/api/ints")
    public ResponseEntity<IntsResponse> listBigInt()
    {
        return ResponseEntity.ok(new IntsResponse(List.of(
            new BigIntAppGeneratedExplicitMappingEntity("one"),
            new BigIntAppGeneratedExplicitMappingEntity("two")
        )));
    }

    @Operation(summary = "List sample data with UUID IDs", description = "List sample data with UUID IDs")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "OK", content = {
            @Content(mediaType = "application/json", schema = @Schema(implementation = UuidsResponse.class))
        })
    })
    @GetMapping("/api/uuids")
    public ResponseEntity<UuidsResponse> listUuids()
    {
        return ResponseEntity.ok(new UuidsResponse(List.of(
            new UuidAppGeneratedExplicitMappingEntity("one"),
            new UuidAppGeneratedExplicitMappingEntity("two")
        )));
    }

    @Operation(summary = "Filter sample data by typed ids", description = "Filter sample data by typed ids given as a @ParameterObject")
    @GetMapping("/api/filter")
    public ResponseEntity<String> filter(@ParameterObject final IdsFilter filter)
    {
        return ResponseEntity.ok(String.valueOf(filter));
    }

    @Operation(summary = "Sample data with nullable typed ids", description = "Sample data with nullable typed ids")
    @GetMapping("/api/nullable")
    public ResponseEntity<NullableIdsResponse> nullableIds()
    {
        return ResponseEntity.ok(new NullableIdsResponse(null, null, UuidAppGeneratedExplicitMappingEntityId.random()));
    }

    public record IdsFilter(
        @Parameter(description = "Filter by UUID id") @Nullable UuidAppGeneratedExplicitMappingEntityId uuidId,
        @Parameter(description = "Filter by bigint id") @Nullable BigIntAppGeneratedExplicitMappingEntityId bigIntId,
        @Parameter(description = "Filter by any of these bigint ids") @Nullable List<BigIntAppGeneratedExplicitMappingEntityId> bigIntIds,
        @Parameter(description = "Page number") @Nullable Integer page
    )
    {

    }

    public record NullableIdsResponse(
        @Nullable UuidAppGeneratedExplicitMappingEntityId uuidId,
        @Nullable BigIntAppGeneratedExplicitMappingEntityId bigIntId,
        UuidAppGeneratedExplicitMappingEntityId nonNullUuidId
    )
    {

    }

    public record UuidsResponse(List<UuidAppGeneratedExplicitMappingEntity> items)
    {

    }

    public record IntsResponse(List<BigIntAppGeneratedExplicitMappingEntity> items)
    {

    }

}
