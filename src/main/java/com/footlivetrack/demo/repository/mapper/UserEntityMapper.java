package com.footlivetrack.demo.repository.mapper;

import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.entity.UserEntity;
import com.footlivetrack.demo.service.mapper.UserMapper;


public class UserEntityMapper {

    public static UserEntity toEntity(User user) {
        return UserMapper.toEntity(user);
    }

    public static User toDomain(UserEntity entity) {
        return UserMapper.toDomain(entity);
    }
}