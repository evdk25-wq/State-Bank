package com.statebank.infrastructure.adapter.in.web.dto;

import java.util.List;

public record ClientResponse(
        Long id,
        String firstName,
        String lastName,
        List<AccountResponse> accounts
) {
}
