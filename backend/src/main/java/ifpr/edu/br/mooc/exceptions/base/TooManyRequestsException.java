package ifpr.edu.br.mooc.exceptions.base;

public class TooManyRequestsException extends RuntimeException {

    public TooManyRequestsException(String message) {
        super(message);
    }
}
