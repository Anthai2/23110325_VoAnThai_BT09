package vn.iotstar.graphql.input;

import java.util.List;

public record ProductInput(
        String title,
        Integer quantity,
        String desc,
        Double price,
        Long ownerId,
        List<Long> categoryIds
) {
}