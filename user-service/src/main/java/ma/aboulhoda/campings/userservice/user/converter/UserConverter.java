package ma.aboulhoda.campings.userservice.user.converter;

import ma.aboulhoda.campings.common.client.userservice.user.dto.response.UserInternalDto;
import ma.aboulhoda.campings.userservice.user.User;
import ma.aboulhoda.campings.userservice.user.dto.request.UserCreateRequestDto;
import ma.aboulhoda.campings.userservice.user.dto.request.UserUpdateRequestDto;
import ma.aboulhoda.campings.userservice.user.dto.response.UserDto;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class UserConverter {

    public User convert(UserCreateRequestDto dto) {
        User user = new User();
        BeanUtils.copyProperties(dto, user);
        return user;
    }

    public User convert(UserUpdateRequestDto dto) {
        User user = new User();
        BeanUtils.copyProperties(dto, user);
        return user;
    }

    public UserDto convert(User user, Set<String> roles) {
        UserDto dto = new UserDto();
        BeanUtils.copyProperties(user, dto);
        dto.setRoles(roles);
        return dto;
    }

    public UserInternalDto toInternal(User user) {
        UserInternalDto dto = new UserInternalDto();
        BeanUtils.copyProperties(user, dto);
        return dto;
    }
}
