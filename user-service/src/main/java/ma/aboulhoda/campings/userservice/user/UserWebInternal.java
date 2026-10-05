package ma.aboulhoda.campings.userservice.user;

import ma.aboulhoda.campings.common.client.userservice.user.dto.response.UserInternalDto;
import ma.aboulhoda.campings.common.system.dto.response.Result;
import ma.aboulhoda.campings.userservice.user.converter.UserConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Service-to-service endpoints. The gateway does not route /internal/**, so they are not public.
 */
@RestController
@RequestMapping("/internal/users")
@RequiredArgsConstructor
public class UserWebInternal {
    private final UserRepo repo;
    private final UserConverter userConverter;

    @GetMapping
    public Result<List<UserInternalDto>> findByIds(@RequestParam List<String> ids) {
        return Result.success(repo.findByIdIn(ids).stream().map(userConverter::toInternal).toList());
    }
}
