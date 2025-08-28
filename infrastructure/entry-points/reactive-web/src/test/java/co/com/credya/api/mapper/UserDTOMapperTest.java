package co.com.credya.api.mapper;

import co.com.credya.api.dto.CreateUserDTO;
import co.com.credya.api.dto.UserDTO;
import co.com.credya.model.user.User;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class UserDTOMapperTest {

    private final UserDTOMapperImpl mapper = new UserDTOMapperImpl();

    @Test
    void shouldMapCreateUserDTOToModel() {
        CreateUserDTO dto = new CreateUserDTO(
                "Sergio", "Sosa", LocalDate.of(1990,1,1),
                "Calle 123", "3001234567", "test@email.com",
                BigDecimal.valueOf(1200)
        );

        User model = mapper.toModel(dto);

        assertThat(model.getFirstName()).isEqualTo(dto.firstName());
        assertThat(model.getEmail()).isEqualTo(dto.email());
        assertThat(model.getBaseSalary()).isEqualTo(dto.baseSalary());
    }

    @Test
    void shouldMapModelToUserDTO() {
        User user = User.builder()
                .firstName("Sergio")
                .lastName("Sosa")
                .birthDate(LocalDate.of(1990,1,1))
                .address("Calle 123")
                .phone("3001234567")
                .email("test@email.com")
                .baseSalary(BigDecimal.valueOf(1200))
                .build();

        UserDTO response = mapper.toResponse(user);

        assertThat(response.getFirstName()).isEqualTo(user.getFirstName());
        assertThat(response.getEmail()).isEqualTo(user.getEmail());
        assertThat(response.getBaseSalary()).isEqualTo(user.getBaseSalary());
    }
}
