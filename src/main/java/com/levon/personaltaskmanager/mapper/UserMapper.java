package com.levon.personaltaskmanager.mapper;

import com.levon.personaltaskmanager.dto.UserCreateRequestDto;
import com.levon.personaltaskmanager.dto.UserResponseDto;
import com.levon.personaltaskmanager.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponseDto toDto(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    User toEntity(UserCreateRequestDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    User updateEntityFromDto(UserCreateRequestDto dto, @MappingTarget User user);
}
