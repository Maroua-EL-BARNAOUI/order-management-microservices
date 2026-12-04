package ma.enset.ordermanagement.api.customer;

import java.util.UUID;

public record CustomerDto(UUID id, String name, String address, String email, String phone) {}
