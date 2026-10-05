package ma.aboulhoda.campings.userservice.user;

import ma.aboulhoda.campings.common.system.config.UserContextHolder;
import ma.aboulhoda.campings.common.system.dto.response.Result;
import ma.aboulhoda.campings.userservice.user.converter.UserConverter;
import ma.aboulhoda.campings.userservice.user.dto.request.UserCreateRequestDto;
import ma.aboulhoda.campings.userservice.user.dto.request.UserUpdateRequestDto;
import ma.aboulhoda.campings.userservice.user.dto.response.UserDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Sign-up and profile endpoints. Logging in happens against Keycloak's token endpoint, not here.
 */
@RestController
@RequestMapping("/v1/users")
@RequiredArgsConstructor
public class UserWeb {
    private final UserService userService;
    private final UserConverter userConverter;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Result<UserDto> register(@Valid @RequestBody UserCreateRequestDto dto) {
        User saved = userService.register(userConverter.convert(dto), dto.getPassword(), dto.getAccountType());
        return Result.created(userConverter.convert(saved, null));
    }

    @GetMapping("/me")
    public Result<UserDto> me() {
        return Result.success(userConverter.convert(userService.me(), UserContextHolder.getUserInfo().roles()));
    }

    @PutMapping("/me")
    public Result<UserDto> update(@Valid @RequestBody UserUpdateRequestDto dto) {
        User updated = userService.update(userConverter.convert(dto));
        return Result.success(userConverter.convert(updated, UserContextHolder.getUserInfo().roles()));
    }

    /** Lets a camper start hosting. Refresh the token afterwards to get the new role. */
    @PostMapping("/me/host")
    public Result<Void> becomeHost() {
        userService.becomeHost();
        return Result.success();
    }
}
