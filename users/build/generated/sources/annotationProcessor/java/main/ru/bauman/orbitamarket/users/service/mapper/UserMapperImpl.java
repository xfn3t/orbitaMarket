package ru.bauman.orbitamarket.users.service.mapper;

import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import ru.bauman.orbitamarket.users.entity.User;
import ru.bauman.orbitamarket.users.service.dto.UserDto;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-11T01:06:57+0300",
    comments = "version: 1.6.3, compiler: IncrementalProcessingEnvironment from gradle-java-compiler-worker-9.5.1.jar, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public UserDto toDto(User user) {
        if ( user == null ) {
            return null;
        }

        UUID uid = null;
        String login = null;
        String fullName = null;

        uid = user.getUid();
        login = user.getLogin();
        fullName = user.getFullName();

        UserDto userDto = new UserDto( uid, login, fullName );

        return userDto;
    }
}
