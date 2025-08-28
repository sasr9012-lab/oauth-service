package co.com.credya.usecase.user;

import co.com.credya.model.exception.DomainValidationException;
import co.com.credya.model.user.User;
import co.com.credya.model.user.gateways.UserRepository;
import co.com.credya.model.validator.UserValidator;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.logging.Logger;

@RequiredArgsConstructor
public class UserUseCase {

    private static final Logger log = Logger.getLogger(UserUseCase.class.getName());

    private final UserRepository userRepository;
    private final UserValidator userValidator;

    public Mono<User> saveUser(User user) {
        log.info("Starting saveUser for email=" + user.getEmail());

        return userRepository.existsByEmail(user.getEmail())
                .flatMap(exists -> {
                    if (exists) {
                        log.warning("Email '" + user.getEmail() + "' is already registered");
                        return Mono.error(new DomainValidationException(
                                "Email '" + user.getEmail() + "' is already registered"));
                    }

                    log.info("Validating user " + user);
                    userValidator.validate(user);

                    log.info("Saving user " + user);
                    return userRepository.save(user)
                            .doOnSuccess(savedUser -> log.info("User saved successfully: " + savedUser));
                });
    }
}
