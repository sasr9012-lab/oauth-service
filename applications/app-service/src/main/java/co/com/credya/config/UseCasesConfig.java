package co.com.credya.config;

import co.com.credya.model.user.gateways.UserRepository;
import co.com.credya.model.validator.UserValidator;
import co.com.credya.usecase.user.UserUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;

@Configuration
@ComponentScan(basePackages = "co.com.credya.usecase",
        includeFilters = {
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = "^.+UseCase$")
        },
        useDefaultFilters = false)
public class UseCasesConfig {
        @Bean
        public UserValidator userValidator() {
                return new UserValidator();
        }

        @Bean
        public UserUseCase userUseCase(UserRepository userRepository, UserValidator userValidator) {
                return new UserUseCase(userRepository, userValidator);
        }

}
