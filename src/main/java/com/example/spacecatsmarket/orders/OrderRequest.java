package com.example.spacecatsmarket.orders;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record OrderRequest(@NotBlank @Email @Size(max=255) String customerEmail,
                           @NotEmpty List<@NotBlank @Size(max=255) String> catNames,
                           @NotEmpty List<@NotNull @Valid Line> items) {
    public record Line(@NotBlank String productId, @Positive int quantity) {}
}
