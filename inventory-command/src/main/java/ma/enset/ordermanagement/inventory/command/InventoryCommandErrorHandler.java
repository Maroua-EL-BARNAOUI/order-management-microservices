package ma.enset.ordermanagement.inventory.command;

import org.axonframework.commandhandling.CommandExecutionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.concurrent.TimeoutException;

@RestControllerAdvice
public class InventoryCommandErrorHandler {
    @ExceptionHandler(CommandExecutionException.class)
    public ProblemDetail commandFailed(CommandExecutionException exception) {
        if (exception.getDetails().orElse(null) instanceof InventoryCommandConfiguration.Failure failure) {
            var status = switch (failure.kind()) {
                case NOT_FOUND -> HttpStatus.NOT_FOUND;
                case INVALID_REQUEST -> HttpStatus.BAD_REQUEST;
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
