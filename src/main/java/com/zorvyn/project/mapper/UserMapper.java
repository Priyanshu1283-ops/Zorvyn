package com.zorvyn.project.mapper;

import com.zorvyn.project.dto.response.UserResponse;
import com.zorvyn.project.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toResponse(User user);
}
