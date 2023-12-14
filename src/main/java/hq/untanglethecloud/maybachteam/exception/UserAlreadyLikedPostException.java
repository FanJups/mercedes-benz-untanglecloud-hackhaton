package hq.untanglethecloud.maybachteam.exception;

public class UserAlreadyLikedPostException extends RuntimeException {
    public UserAlreadyLikedPostException(String message) {
        super(message);
    }
}
