package co.com.credya.api.mapper;

import co.com.credya.api.dto.CreateUserDTO;
import co.com.credya.api.dto.UserDTO;
import co.com.credya.model.user.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserDTOMapper {
    UserDTO toResponse(User user);
    User toModel(CreateUserDTO createUserDTO);
}
