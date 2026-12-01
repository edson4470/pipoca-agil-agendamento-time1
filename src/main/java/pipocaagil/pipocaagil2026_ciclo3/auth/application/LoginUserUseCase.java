package pipocaagil.pipocaagil2026_ciclo3.auth.application;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pipocaagil.pipocaagil2026_ciclo3.auth.domain.User;
import pipocaagil.pipocaagil2026_ciclo3.auth.domain.UserRepository;
import pipocaagil.pipocaagil2026_ciclo3.scheduling.domain.Patient;
import pipocaagil.pipocaagil2026_ciclo3.scheduling.domain.PatientRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class LoginUserUseCase {
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginUserUseCase(
            UserRepository userRepository,
            PatientRepository patientRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User execute(String identificador, String password) {
        if (identificador == null || identificador.isBlank()
                || password == null || password.isBlank()) {
            return null;
        }

        List<User> usuarios = buscarUsuarios(identificador);

        for (User user : usuarios) {
            if (user.getPassword() == null) {
                continue;
            }

            boolean senhaProtegida = isBcryptHash(user.getPassword());
            boolean senhaCorreta = senhaProtegida
                    ? passwordEncoder.matches(password, user.getPassword())
                    : MessageDigest.isEqual(
                            password.getBytes(StandardCharsets.UTF_8),
                            user.getPassword().getBytes(StandardCharsets.UTF_8)
                    );

            if (!senhaCorreta) {
                continue;
            }

            // Converte a senha antiga em texto para hash após um login válido.
            if (!senhaProtegida) {
                User usuarioAtualizado = new User(
                        user.getId(),
                        user.getUserName(),
                        user.getEmail(),
                        user.getBirthDate(),
                        password,
                        user.getUserType(),
                        user.getPatientId()
                );

                userRepository.save(usuarioAtualizado);
            }

            return user;
        }

        return null;
    }

    private List<User> buscarUsuarios(String identificador) {
        String texto = identificador.trim();

        if (texto.contains("@")) {
            User user = userRepository.findByEmail(
                    texto.toLowerCase(Locale.ROOT)
            );

            return user == null ? List.of() : List.of(user);
        }

        String numeros = texto.replaceAll("\\D", "");
        Set<String> emails = new LinkedHashSet<>();

        // Tenta CPF quando a entrada tem 11 dígitos.
        if (numeros.length() == 11) {
            Patient paciente = patientRepository.findByCPF(numeros);
            adicionarEmail(emails, paciente);
        }

        // Tenta telefone celular ou fixo, com e sem o código do Brasil.
        for (String telefone : variantesTelefone(numeros)) {
            for (Patient paciente :
                    patientRepository.findAllByCellPhone(telefone)) {
                adicionarEmail(emails, paciente);
            }

            for (Patient paciente :
                    patientRepository.findAllByLandPhone(telefone)) {
                adicionarEmail(emails, paciente);
            }
        }

        List<User> usuarios = new ArrayList<>();

        for (String email : emails) {
            User user = userRepository.findByEmail(email);

            if (user != null) {
                usuarios.add(user);
            }
        }

        return usuarios;
    }

    private void adicionarEmail(Set<String> emails, Patient paciente) {
        if (paciente != null
                && paciente.getEmail() != null
                && !paciente.getEmail().isBlank()) {
            emails.add(paciente.getEmail().trim().toLowerCase(Locale.ROOT));
        }
    }

    private List<String> variantesTelefone(String numeros) {
        String numeroLocal = numeros;

        if (numeros.startsWith("55")
                && (numeros.length() == 12 || numeros.length() == 13)) {
            numeroLocal = numeros.substring(2);
        }

        if (numeroLocal.length() != 10 && numeroLocal.length() != 11) {
            return List.of();
        }

        return List.of(
                numeroLocal,
                "55" + numeroLocal,
                "+55" + numeroLocal
        );
    }

    private boolean isBcryptHash(String password) {
        return password != null
                && (password.startsWith("$2a$")
                || password.startsWith("$2b$")
                || password.startsWith("$2y$"));
    }
}