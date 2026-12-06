package pipocaagil.pipocaagil2026_ciclo3.auth.application;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pipocaagil.pipocaagil2026_ciclo3.auth.domain.User;
import pipocaagil.pipocaagil2026_ciclo3.auth.domain.UserRepository;
import pipocaagil.pipocaagil2026_ciclo3.auth.domain.UserType;
import pipocaagil.pipocaagil2026_ciclo3.scheduling.domain.Patient;
import pipocaagil.pipocaagil2026_ciclo3.scheduling.domain.PatientRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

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
        Set<UUID> patientIds = new LinkedHashSet<>();
        Set<String> emails = new LinkedHashSet<>();
        List<Patient> pacientesEncontrados = new ArrayList<>();

        // Primeiro tenta encontrar a conta pelo CPF vinculado ao paciente.
        if (numeros.length() == 11) {
            Patient paciente = patientRepository.findByCPF(numeros);
            if (paciente != null) {
                pacientesEncontrados.add(paciente);
            }
        }

        // Também mantém o login por celular ou telefone fixo para contas existentes.
        for (String telefone : variantesTelefone(numeros)) {
            pacientesEncontrados.addAll(
                    patientRepository.findAllByCellPhone(telefone)
            );
            pacientesEncontrados.addAll(
                    patientRepository.findAllByLandPhone(telefone)
            );
        }

        for (Patient paciente : pacientesEncontrados) {
            if (paciente.getId() != null) {
                patientIds.add(paciente.getId().id());
            }

            // Mantém compatibilidade com cadastros antigos associados por e-mail.
            adicionarEmail(emails, paciente);
        }

        Map<UUID, User> usuarios = new LinkedHashMap<>();

        for (UUID patientId : patientIds) {
            User user = userRepository.findByPatientIdAndUserType(
                    patientId,
                    UserType.PATIENT
            );

            if (user != null && user.getId() != null) {
                usuarios.putIfAbsent(user.getId().id(), user);
            }
        }

        for (String email : emails) {
            User user = userRepository.findByEmail(email);

            if (user != null && user.getId() != null) {
                usuarios.putIfAbsent(user.getId().id(), user);
            }
        }

        return new ArrayList<>(usuarios.values());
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