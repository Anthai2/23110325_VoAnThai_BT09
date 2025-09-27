package vn.iotstar.graphql.input;

import java.util.List;

public record UserInput(
        String fullname,
        String email,
        String password,
        String phone,
        List<Long> categoryIds
) { }