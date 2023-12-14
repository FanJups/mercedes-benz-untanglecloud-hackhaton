package hq.untanglethecloud.maybachteam.exception;

public class UserNameAlreadyPresentException extends RuntimeException {
    public UserNameAlreadyPresentException(String message) {
        super(message);
    }
}
