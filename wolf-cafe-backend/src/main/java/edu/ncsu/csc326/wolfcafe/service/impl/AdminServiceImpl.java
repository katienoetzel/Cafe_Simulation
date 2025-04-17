/**
 *
 */
package edu.ncsu.csc326.wolfcafe.service.impl;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import edu.ncsu.csc326.wolfcafe.config.Roles;
import edu.ncsu.csc326.wolfcafe.dto.RegisterDto;
import edu.ncsu.csc326.wolfcafe.dto.UserDto;
import edu.ncsu.csc326.wolfcafe.entity.Role;
import edu.ncsu.csc326.wolfcafe.entity.User;
import edu.ncsu.csc326.wolfcafe.exception.ResourceNotFoundException;
import edu.ncsu.csc326.wolfcafe.exception.WolfCafeAPIException;
import edu.ncsu.csc326.wolfcafe.mapper.UserMapper;
import edu.ncsu.csc326.wolfcafe.repository.RoleRepository;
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

    private final UserRepository  userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthService     authService;
    private final ModelMapper     modelMapper;
    private final RoleRepository  roleRepository;

    @Override
    public String createStaff ( final RegisterDto registerDto ) {
        // Validate that given role is ROLE_STAFF
        if ( registerDto.getRole() == null
                || ! ( registerDto.getRole().name().equals( Roles.UserRoles.ROLE_CHEF.name() )
                        || registerDto.getRole().name().equals( Roles.UserRoles.ROLE_MANAGER.name() ) ) ) {
            throw new WolfCafeAPIException( HttpStatus.BAD_REQUEST,
                    "Only ROLE_CHEF and ROLE_MANAGER is allowed when creating staff." );
        }

        // Delegate user creation to authService.register
        return authService.register( registerDto );

    }

    /**
     * Returns all staff
     *
     * @return a list of staff
     */
    @Override
    public List<UserDto> getStaff () {
        final Collection<Role> roles = new HashSet<Role>();
        roles.add( roleRepository.findByName( "ROLE_CHEF" ) );
        final List<User> staff = userRepository.findByRoles( roles );
        roles.clear();
        roles.add( roleRepository.findByName( "ROLE_MANAGER" ) );
        final List<User> managers = userRepository.findByRoles( roles );
        staff.addAll( managers );
        return staff.stream().map( ( staffMember ) -> modelMapper.map( staffMember, UserDto.class ) )
                .collect( Collectors.toList() );
    }

    /**
     * Returns all customers
     *
     * @return a list of customers
     */
    @Override
    public List<UserDto> getCustomers () {
        final Collection<Role> roles = new HashSet<Role>();
        roles.add( roleRepository.findByName( "ROLE_CUSTOMER" ) );
        final List<User> customers = userRepository.findByRoles( roles );
        return customers.stream().map( ( customer ) -> modelMapper.map( customer, UserDto.class ) )
                .collect( Collectors.toList() );
    }

    @Override
    public UserDto editUser ( final UserDto userDto ) {
        final User existingUser = userRepository.findById( userDto.getId() )
                .orElseThrow( () -> new ResourceNotFoundException( "User not found with id " + userDto.getId() ) );

        if ( containsAdminRole( existingUser ) ) {
            throw new WolfCafeAPIException( HttpStatus.FORBIDDEN, "Admins cannot edit other admins." );
        }

        existingUser.setName( userDto.getName() );
        existingUser.setUsername( userDto.getUsername() );
        existingUser.setEmail( userDto.getEmail() );
        existingUser.setPassword( passwordEncoder.encode( userDto.getPassword() ) );

        final User updatedUser = userRepository.save( existingUser );
        return UserMapper.mapToUserDto( updatedUser );

    }

    @Override
    public void deleteUserById ( final Long id ) {
        final User user = userRepository.findById( id )
                .orElseThrow( () -> new ResourceNotFoundException( "User not found with id " + id ) );

        if ( containsAdminRole( user ) ) {
            throw new WolfCafeAPIException( HttpStatus.FORBIDDEN, "Admins cannot delete other admins." );
        }

        userRepository.deleteById( id );

    }

    /**
     * Helper method to determine if given User to edit is Admin role
     *
     * @param user
     *            user to verify role
     * @return whether user contains admin role
     */
    private boolean containsAdminRole ( final User user ) {
        return user.getRoles().stream().anyMatch( role -> Roles.ROLE_ADMIN.equals( role.getName() ) );
    }

}
