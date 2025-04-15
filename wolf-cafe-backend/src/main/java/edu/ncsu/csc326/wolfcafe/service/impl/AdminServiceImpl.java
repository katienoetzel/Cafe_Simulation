/**
 * 
 */
package edu.ncsu.csc326.wolfcafe.service.impl;


import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import edu.ncsu.csc326.wolfcafe.config.Roles;
import edu.ncsu.csc326.wolfcafe.dto.RegisterDto;
import edu.ncsu.csc326.wolfcafe.dto.UserDto;
import edu.ncsu.csc326.wolfcafe.entity.User;
import edu.ncsu.csc326.wolfcafe.exception.ResourceNotFoundException;
import edu.ncsu.csc326.wolfcafe.exception.WolfCafeAPIException;
import edu.ncsu.csc326.wolfcafe.mapper.UserMapper;
import edu.ncsu.csc326.wolfcafe.repository.UserRepository;
import edu.ncsu.csc326.wolfcafe.service.AdminService;
import edu.ncsu.csc326.wolfcafe.service.AuthService;
import lombok.AllArgsConstructor;

/**
 * Implemented Admin Service.
 */
@Service
@AllArgsConstructor
public class AdminServiceImpl implements AdminService {
	
	private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;


	@Override
	public String createStaff(RegisterDto registerDto) {
		// Validate that given role is ROLE_STAFF
	    if (registerDto.getRole() == null || !registerDto.getRole().name().equals(Roles.UserRoles.ROLE_STAFF.name())) {
	        throw new WolfCafeAPIException(HttpStatus.BAD_REQUEST, "Only ROLE_STAFF is allowed when creating staff.");
	    }

	    // Delegate user creation to authService.register
	    return authService.register(registerDto);
        
	}

	@Override
	public UserDto editUser(UserDto userDto) {
		User existingUser = userRepository.findById(userDto.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userDto.getId()));

        if (containsAdminRole(existingUser)) {
            throw new WolfCafeAPIException(HttpStatus.FORBIDDEN, "Admins cannot edit other admins.");
        }
        
        existingUser.setName(userDto.getName());
        existingUser.setUsername(userDto.getUsername());
        existingUser.setEmail(userDto.getEmail());
        existingUser.setPassword(passwordEncoder.encode(userDto.getPassword()));
        
        User updatedUser = userRepository.save(existingUser);
        return UserMapper.mapToUserDto(updatedUser);
        
	}

	@Override
	public void deleteUserById(Long id) {
		User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));

        if (containsAdminRole(user)) {
            throw new WolfCafeAPIException(HttpStatus.FORBIDDEN, "Admins cannot delete other admins.");
        }

        userRepository.deleteById(id);

	}
	
	/**
	 * Helper method to determine if given User to edit is Admin role
	 * @param user user to verify role
	 * @return whether user contains admin role
	 */
	private boolean containsAdminRole(User user) {
        return user.getRoles().stream()
                .anyMatch(role -> Roles.ROLE_ADMIN.equals(role.getName()));
    }

}
