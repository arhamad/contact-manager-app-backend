package edu.qou.contact.manager.app.backend.auth.model.mapper;

import edu.qou.contact.manager.app.backend.auth.model.dto.UserResponse;
import edu.qou.contact.manager.app.backend.auth.model.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toUserResponse(User user);
}
