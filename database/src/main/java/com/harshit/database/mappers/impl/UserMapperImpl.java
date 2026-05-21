package com.harshit.database.mappers.impl;

import com.harshit.database.domain.dto.UserDto;
import com.harshit.database.domain.entities.UserEntity;
import com.harshit.database.mappers.Mapper;
import org.springframework.stereotype.Component;

@Component
public class UserMapperImpl implements Mapper<UserEntity, UserDto> {

    @Override
    public UserEntity mapFrom(UserDto userDto) {
        return UserEntity.builder()
                .username(userDto.getUsername())
                // Notice we do NOT map the password or role here!
                // The AuthService will handle hashing the password and assigning the role manually.
                .build();
    }

    @Override
    public UserDto mapTo(UserEntity userEntity) {
        return UserDto.builder()
                .username(userEntity.getUsername())
                .role(userEntity.getRole())
                // Notice we do NOT map the password back to the DTO.
                // We never want the hashed password leaving the server.
                .build();
    }
}