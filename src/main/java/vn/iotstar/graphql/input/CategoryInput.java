package vn.iotstar.graphql.input;

import java.util.List;

public record CategoryInput(
        String name,
        String images,
        List<Long> productIds,
        List<Long> userIds
) {
}