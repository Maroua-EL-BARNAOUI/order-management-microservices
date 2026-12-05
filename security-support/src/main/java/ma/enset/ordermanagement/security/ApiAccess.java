package ma.enset.ordermanagement.security;

public final class ApiAccess {
    public static final String ADMIN = "ADMIN";
    public static final String USER = "USER";
    public static final String ADMIN_ACTUATOR_PATH = "/actuator/**";
    public static final String HEALTH_PATH = "/actuator/health/**";
    public static final String API_PATH = "/api/**";
    public static final String QUERY_PATH = "/api/query/**";
    public static final String NEW_ORDER_PATH = "/api/command/orders";
    public static final String COMMAND_PATH = "/api/command/**";

    private ApiAccess() {}
}
