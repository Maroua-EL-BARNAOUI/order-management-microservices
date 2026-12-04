package ma.enset.ordermanagement.inventory.command;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;

final class InventoryValidation {
    private InventoryValidation() {}

    static void validate(Object command, Validator validator) {
        var violations = validator.validate(command);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
