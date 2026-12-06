package pipocaagil.pipocaagil2026_ciclo3.scheduling.application;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import pipocaagil.pipocaagil2026_ciclo3.auth.application.SaveUserUserCase;
import pipocaagil.pipocaagil2026_ciclo3.auth.application.request.UserRequest;
import pipocaagil.pipocaagil2026_ciclo3.exception.PatientAlreadyExistsException;
import pipocaagil.pipocaagil2026_ciclo3.scheduling.domain.Patient;
import pipocaagil.pipocaagil2026_ciclo3.scheduling.domain.PatientRepository;
import pipocaagil.pipocaagil2026_ciclo3.scheduling.infrastructure.http.request.PatientRequest;

import static pipocaagil.pipocaagil2026_ciclo3.auth.domain.UserType.PATIENT;

@Service
public class SavePatienteUseCase {
    private final PatientRepository patientRepository;
    private final SaveUserUserCase saveUserUserCase;

    public SavePatienteUseCase(
            PatientRepository patientRepository,
            SaveUserUserCase saveUserUserCase
    ) {
        this.patientRepository = patientRepository;
        this.saveUserUserCase = saveUserUserCase;
    }

    @Transactional
    public void execute(PatientRequest request) {
        if (patientRepository.findByCPF(request.CPF()) != null) {
            throw new PatientAlreadyExistsException(
                    "Já existe um cadastro com este CPF."
            );
        }

        Patient patient = new Patient(
                request.name().trim(),
                request.CPF(),
                null,
                null,
                request.cellPhone(),
                null,
                null
        );

        Patient pacienteSalvo = patientRepository.save(patient);

        UserRequest userRequest = new UserRequest(
                pacienteSalvo.getName(),
                null,
                null,
                null,
                PATIENT,
                request.password(),
                request.password(),
                pacienteSalvo.getId().id()
        );

        saveUserUserCase.execute(userRequest);
    }
}