package ro.utilitybills.common;

/** Aruncata cand operatia intra in conflict cu datele existente -> 409 Conflict. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
