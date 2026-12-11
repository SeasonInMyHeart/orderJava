package com.family.ordering.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CategorySortRequest(@NotEmpty @Size(max = 100) List<@NotNull @Valid Item> items) {

    public record Item(@NotNull @Positive Long id, @NotNull @Positive Integer sortOrder) {
    }
}
