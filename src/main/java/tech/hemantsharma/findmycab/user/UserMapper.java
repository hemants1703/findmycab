package tech.hemantsharma.findmycab.user;

import org.mapstruct.Mapper;
import tech.hemantsharma.findmycab.user.dto.UserProfileResponseDto;
import tech.hemantsharma.findmycab.user.model.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserProfileResponseDto toUserProfileResponseDto(User user);
}
