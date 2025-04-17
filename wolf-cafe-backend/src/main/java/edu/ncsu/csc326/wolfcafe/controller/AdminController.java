/**
 *
 */
package edu.ncsu.csc326.wolfcafe.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.ncsu.csc326.wolfcafe.dto.RegisterDto;
import edu.ncsu.csc326.wolfcafe.dto.UserDto;
import edu.ncsu.csc326.wolfcafe.service.AdminService;
import lombok.AllArgsConstructor;

/**
 * Controller for admin functionality.
 */
@CrossOrigin ( "*" )
@RestController
@RequestMapping ( "/api/admin" )
@AllArgsConstructor
public class AdminController {

    /** Link to AdminService */
    private final AdminService adminService;

    /**
     * Creates a new staff user. Requires the ADMIN role.
     *
     * @param registerDto
     *            object with registration info
     * @return response indicating success
     */
    @PreAuthorize ( "hasRole('ADMIN')" )
    @PostMapping ( "/staff" )
    public ResponseEntity<String> createStaff ( @RequestBody final RegisterDto registerDto ) {
        final String response = adminService.createStaff( registerDto );
        return new ResponseEntity<>( response, HttpStatus.CREATED );
    }

    /**
     * Returns all staff users. Requires the ADMIN role.
     *
     * @return response indicating success containing the list
     */
    @PreAuthorize ( "hasRole('ADMIN')" )
    @GetMapping ( "/staff" )
    public ResponseEntity<List<UserDto>> getStaff () {
        final List<UserDto> staff = adminService.getStaff();
        return ResponseEntity.ok( staff );
    }

    /**
     * Returns all customer users. Requires the ADMIN role.
     *
     * @return response indicating success containing the list
     */
    @PreAuthorize ( "hasRole('ADMIN')" )
    @GetMapping ( "/customers" )
    public ResponseEntity<List<UserDto>> getCustomers () {
        final List<UserDto> customers = adminService.getCustomers();
        return ResponseEntity.ok( customers );
    }

    /**
     * Edits a user's information. Requires the ADMIN role.
     *
     * @param userDto
     *            updated user data
     * @return the updated user object
     */
    @PreAuthorize ( "hasRole('ADMIN')" )
    @PutMapping ( "/user" )
    public ResponseEntity<UserDto> editUser ( @RequestBody final UserDto userDto ) {
        final UserDto updatedUser = adminService.editUser( userDto );
        return new ResponseEntity<>( updatedUser, HttpStatus.OK );
    }

    /**
     * Deletes a user by ID. Requires the ADMIN role.
     *
     * @param id
     *            the ID of the user to delete
     * @return response indicating success
     */
    @PreAuthorize ( "hasRole('ADMIN')" )
    @DeleteMapping ( "/user/{id}" )
    public ResponseEntity<String> deleteUser ( @PathVariable ( "id" ) final Long id ) {
        adminService.deleteUserById( id );
        return ResponseEntity.ok( "User deleted successfully." );
    }

}
