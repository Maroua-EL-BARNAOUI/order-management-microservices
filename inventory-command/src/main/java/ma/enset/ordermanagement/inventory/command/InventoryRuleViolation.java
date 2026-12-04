package ma.enset.ordermanagement.inventory.command;

class InventoryRuleViolation extends RuntimeException {
    InventoryRuleViolation(String message) {
        super(message);
    }
}
