package ma.aboulhoda.campings.common.client.userservice.user;

import ma.aboulhoda.campings.common.client.userservice.UserServiceClient;
import ma.aboulhoda.campings.common.client.userservice.user.dto.response.UserInternalDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserClientService {
    private final UserServiceClient userClient;

    /** Looks users up by id. Missing or unreachable users are simply absent from the map. */
    public Map<String, UserInternalDto> findByIds(Collection<String> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        List<UserInternalDto> users = Optional.ofNullable(userClient.findByIds(List.copyOf(ids)).getData()).orElse(List.of());
        return users.stream().collect(Collectors.toMap(UserInternalDto::getId, Function.identity(), (a, b) -> a));
    }
}
