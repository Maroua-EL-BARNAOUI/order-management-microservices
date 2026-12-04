package ma.enset.ordermanagement.api.inventory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryDetails(
        @NotBlank @Size(max = 120) String name,
        @Size(max = 255) String description
) {}
