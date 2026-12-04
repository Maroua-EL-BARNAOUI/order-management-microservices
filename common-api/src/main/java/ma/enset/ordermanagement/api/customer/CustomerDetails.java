package ma.enset.ordermanagement.api.customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CustomerDetails(
        @NotBlank @Size(max = 120) String name,
        @Size(max = 255) String address,
        @NotBlank @Email @Size(max = 254) String email,
        @Size(max = 40) String phone
) {}
