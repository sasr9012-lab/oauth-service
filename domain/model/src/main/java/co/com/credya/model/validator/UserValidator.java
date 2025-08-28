package co.com.credya.model.validator;

import co.com.credya.model.exception.DomainValidationException;
import co.com.credya.model.user.User;

import java.math.BigDecimal;

public class UserValidator {

    public void validate(User user) {
        validateBaseSalary(user);
    }

    private void validateBaseSalary(User user) {
        BigDecimal salary = user.getBaseSalary();
        if (salary.compareTo(BigDecimal.ZERO) < 0 ||
                salary.compareTo(new BigDecimal("15000000")) > 0) {
            throw new DomainValidationException("Base salary must be between 0 and 15000000");
        }
    }
}
