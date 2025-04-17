/**
 * 
 */
package edu.ncsu.csc326.wolfcafe.mapper;

import edu.ncsu.csc326.wolfcafe.dto.UserDto;
import edu.ncsu.csc326.wolfcafe.entity.User;

/**
 * Converts between UserDto and User entity.
 */
public class UserMapper {

	public static UserDto mapToUserDto (User user) {
		return new UserDto(user.getId(), user.getName(), user.getUsername(), 
				user.getEmail(), user.getPassword(), user.getRoles());
	}
	
	public static User mapToUser (UserDto userDto) {
		return new User(userDto.getId(), userDto.getName(), userDto.getUsername(), 
				userDto.getEmail(), userDto.getPassword(), userDto.getRoles());
	}
}
