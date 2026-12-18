package pipocaagil.pipocaagil2026_ciclo3.auth.application;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pipocaagil.pipocaagil2026_ciclo3.auth.domain.User;
import pipocaagil.pipocaagil2026_ciclo3.auth.domain.UserRepository;
import pipocaagil.pipocaagil2026_ciclo3.scheduling.application.FindPacientByCpfUseCase;

import java.util.UUID;

import static pipocaagil.pipocaagil2026_ciclo3.auth.domain.UserType.PATIENT;

@Service
public class LoginUserUseCase {

    private final FindPacientByCpfUseCase findPacientByCpfUseCase;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginUserUseCase(
            FindPacientByCpfUseCase findPacientByCpfUseCase,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.findPacientByCpfUseCase = findPacientByCpfUseCase;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User execute(String identificador, String senha) {
        if (identificador == null || senha == null) {
            return null;
        }

        String cpf = identificador.replaceAll("\\D", "");

        if (!cpf.matches("\\d{11}")) {
            return null;
        }

        var paciente = findPacientByCpfUseCase.execute(cpf).orElse(null);

        if (paciente == null || paciente.getId() == null) {
            return null;
        }

        UUID patientId = paciente.getId().id();

        User user = userRepository.findByPatientIdAndUserType(
                patientId, PATIENT
        );

        if (user == null || user.getPassword() == null) {
            return null;
        }

        String senhaSalva = user.getPassword();

        boolean senhaCriptografada =
                senhaSalva.startsWith("$2a$")
                        || senhaSalva.startsWith("$2b$")
                        || senhaSalva.startsWith("$2y$");

        boolean senhaCorreta = senhaCriptografada
                ? passwordEncoder.matches(senha, senhaSalva)
                : senha.equals(senhaSalva);

        if (!senhaCorreta) {
            return null;
        }

        // Converte a senha antiga para BCrypt após login válido.
        if (!senhaCriptografada) {
            User usuarioAtualizado = new User(
                    user.getId(),
                    user.getUserName(),
                    user.getEmail(),
                    user.getBirthDate(),
                    passwordEncoder.encode(senha),
                    user.getUserType(),
                    user.getPatientId()
            );

            return userRepository.save(usuarioAtualizado);
        }

        return user;
    }
}