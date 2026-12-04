package ma.enset.ordermanagement.order.command;

class OrderRuleViolation extends RuntimeException {
    private final Kind kind;

    OrderRuleViolation(Kind kind, String message) {
        this(kind, message, null);
    }

    OrderRuleViolation(Kind kind, String message, Throwable cause) {
        super(message, cause);
        this.kind = kind;
    }

    Kind kind() {
        return kind;
    }

    enum Kind {
        INVALID_ORDER,
        CONFLICT,
        DEPENDENCY_UNAVAILABLE,
        NOT_FOUND
    }
}
