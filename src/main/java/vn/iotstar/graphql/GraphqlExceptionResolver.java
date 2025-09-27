package vn.iotstar.graphql;

import org.springframework.stereotype.Component;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import graphql.GraphQLError;
import graphql.schema.DataFetchingEnvironment;
import graphql.GraphqlErrorBuilder; // từ graphql-java

@Component
public class GraphqlExceptionResolver extends DataFetcherExceptionResolverAdapter {
    @Override
    protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
        return GraphqlErrorBuilder.newError(env)
                .message(ex.getClass().getSimpleName() + ": " + String.valueOf(ex.getMessage()))
                .build();
    }
}