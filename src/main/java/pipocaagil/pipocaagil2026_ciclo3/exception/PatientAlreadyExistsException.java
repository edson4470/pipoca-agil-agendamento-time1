package pipocaagil.pipocaagil2026_ciclo3.exception;

public class PatientAlreadyExistsException extends BusinessConflictException {
    public PatientAlreadyExistsException(String message) {
        super(message);
    }
}