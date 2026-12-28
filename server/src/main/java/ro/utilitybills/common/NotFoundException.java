package ro.utilitybills.common;

/** Aruncata cand o resursa ceruta nu exista -> 404 Not Found. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
