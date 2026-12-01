package pipocaagil.pipocaagil2026_ciclo3.scheduling.domain;

import java.util.List;

public interface PatientRepository {
    Patient save(Patient patient);

    Patient findByCPF(String CPF);

    Patient findByName(String name);

    List<Patient> findAll();

    List<Patient> findAllByCellPhone(String cellPhone);

    List<Patient> findAllByLandPhone(String landPhone);

    Patient deleteByCPF(String CPF);
}