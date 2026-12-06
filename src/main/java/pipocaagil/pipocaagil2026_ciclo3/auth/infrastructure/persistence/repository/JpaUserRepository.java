package pipocaagil.pipocaagil2026_ciclo3.auth.infrastructure.persistence.repository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;
import pipocaagil.pipocaagil2026_ciclo3.auth.domain.User;
import pipocaagil.pipocaagil2026_ciclo3.auth.domain.UserRepository;
import pipocaagil.pipocaagil2026_ciclo3.auth.domain.UserType;
import pipocaagil.pipocaagil2026_ciclo3.auth.infrastructure.persistence.entity.UserEntity;
import pipocaagil.pipocaagil2026_ciclo3.util.mapper.MapperUser;

import java.util.UUID;

@Repository
public class JpaUserRepository implements UserRepository {
    private final UserEntityRepository userEntityRepository;
    private final MapperUser mapperUser;
    private final PasswordEncoder passwordEncoder;

    public JpaUserRepository(
            UserEntityRepository userEntityRepository,
            MapperUser mapperUser,
            PasswordEncoder passwordEncoder
    ) {
        this.userEntityRepository = userEntityRepository;
        this.mapperUser = mapperUser;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User save(User user) {
        String password = user.getPassword();

        if (password != null && !isBcryptHash(password)) {
            user = new User(
                    user.getId(),
                    user.getUserName(),
                    user.getEmail(),
                    user.getBirthDate(),
                    passwordEncoder.encode(password),
                    user.getUserType(),
                    user.getPatientId()
            );
        }

        UserEntity entity =
                userEntityRepository.save(mapperUser.domainToEntity(user));

        return mapperUser.entityToDomain(entity);
    }

    @Override
    public User findByUserName(String userName) {
        UserEntity entity = userEntityRepository.findByUserName(userName);
        return entity == null ? null : mapperUser.entityToDomain(entity);
    }

    @Override
    public User findByEmail(String email) {
        UserEntity entity = userEntityRepository.findByEmail(email);
        return entity == null ? null : mapperUser.entityToDomain(entity);
    }

    @Override
    public User findByPatientIdAndUserType(UUID patientId, UserType userType) {
        UserEntity entity =
                userEntityRepository.findByPatientIdAndUserType(patientId, userType);

        return entity == null ? null : mapperUser.entityToDomain(entity);
    }

    @Override
    public void deleteById(UUID id) {
        userEntityRepository.deleteById(id);
    }

    private boolean isBcryptHash(String password) {
        return password != null
                && (password.startsWith("$2a$")
                || password.startsWith("$2b$")
                || password.startsWith("$2y$"));
    }
}