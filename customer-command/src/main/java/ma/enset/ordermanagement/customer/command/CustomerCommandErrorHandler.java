package ma.enset.ordermanagement.customer.command;

import org.axonframework.commandhandling.CommandExecutionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.concurrent.TimeoutException;

@RestControllerAdvice
public class CustomerCommandErrorHandler {
    @ExceptionHandler(CommandExecutionException.class)
    public ProblemDetail commandFailed(CommandExecutionException exception) {
        if (exception.getDetails().orElse(null) == CustomerCommandConfiguration.Failure.NOT_FOUND) {
            return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Customer not found.");
        }
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "The command could not be executed.");
    }

    @ExceptionHandler(TimeoutException.class)
    public ProblemDetail commandTimedOut() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.GATEWAY_TIMEOUT,
                "The command acknowledgement did not arrive in time.");
    }
}
