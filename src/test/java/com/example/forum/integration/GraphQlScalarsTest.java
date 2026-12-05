package com.example.forum.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import graphql.scalars.ExtendedScalars;
import graphql.schema.GraphQLScalarType;
import graphql.schema.idl.RuntimeWiring;
import graphql.schema.idl.SchemaGenerator;
import graphql.schema.idl.SchemaParser;
import graphql.schema.idl.TypeDefinitionRegistry;
import graphql.ExecutionResult;
import graphql.GraphQL;
import graphql.schema.DataFetcher;
import java.time.OffsetDateTime;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** FORUMS-6: DateTime and Long scalars still work under graphql-java 22 / extended-scalars 22. */
class GraphQlScalarsTest {

    @Test
    void dateTimeAndLongScalarsSerialize() {
        String sdl = "scalar DateTime\nscalar Long\n"
                + "type Query { stamp: DateTime! big: Long! }";
        TypeDefinitionRegistry registry = new SchemaParser().parse(sdl);
        OffsetDateTime when = OffsetDateTime.parse("2026-01-02T03:04:05Z");
        RuntimeWiring wiring = RuntimeWiring.newRuntimeWiring()
                .scalar(ExtendedScalars.DateTime)
                .scalar(ExtendedScalars.GraphQLLong)
                .type("Query", b -> b
                        .dataFetcher("stamp", (DataFetcher<Object>) e -> when)
                        .dataFetcher("big", (DataFetcher<Object>) e -> 9_000_000_000L))
                .build();
        GraphQL gql = GraphQL.newGraphQL(new SchemaGenerator().makeExecutableSchema(registry, wiring)).build();

        ExecutionResult r = gql.execute("{ stamp big }");
        assertTrue(r.getErrors().isEmpty(), r.getErrors().toString());
        Map<String, Object> data = r.getData();
        assertEquals("2026-01-02T03:04:05.000Z", data.get("stamp"));
        assertEquals(9_000_000_000L, data.get("big"));
    }

    @Test
    void scalarNamesUnchanged() {
        GraphQLScalarType dt = ExtendedScalars.DateTime;
        assertEquals("DateTime", dt.getName());
        assertEquals("Long", ExtendedScalars.GraphQLLong.getName());
    }
}
