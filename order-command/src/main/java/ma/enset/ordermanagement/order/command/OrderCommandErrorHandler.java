package ma.enset.ordermanagement.order.command;

import org.axonframework.commandhandling.CommandExecutionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.concurrent.TimeoutException;

@RestControllerAdvice
public class OrderCommandErrorHandler {
    @ExceptionHandler(CommandExecutionException.class)
    public ProblemDetail commandFailed(CommandExecutionException exception) {
        if (exception.getDetails().orElse(null) instanceof OrderCommandConfiguration.Failure failure) {
            var status = switch (failure.kind()) {
                case INVALID_ORDER -> HttpStatus.BAD_REQUEST;
                case CONFLICT -> HttpStatus.CONFLICT;
                case DEPENDENCY_UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
                case NOT_FOUND -> HttpStatus.NOT_FOUND;
            };
            return ProblemDetail.forStatusAndDetail(status, failure.message());
        }
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "The command could not be executed.");
    }

    @ExceptionHandler(TimeoutException.class)
    public ProblemDetail commandTimedOut() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.GATEWAY_TIMEOUT,
                "The command acknowledgement did not arrive in time.");
    }
}
