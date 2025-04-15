/**
 * 
 */
package edu.ncsu.csc326.wolfcafe.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@CrossOrigin("*")
@RestController
@RequestMapping("/api/admin")
@AllArgsConstructor
public class AdminController {
	
	/** Link to AdminService */
    private AdminService adminService;
    
    /**
     * Creates a new staff user. Requires the ADMIN role.
     * @param registerDto object with registration info
     * @return response indicating success
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/staff")
    public ResponseEntity<String> createStaff(@RequestBody RegisterDto registerDto) {
        String response = adminService.createStaff(registerDto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    /**
     * Edits a user's information. Requires the ADMIN role.
     * @param userDto updated user data
     * @return the updated user object
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/user")
    public ResponseEntity<UserDto> editUser(@RequestBody UserDto userDto) {
        UserDto updatedUser = adminService.editUser(userDto);
        return new ResponseEntity<>(updatedUser, HttpStatus.OK);
    }
    
    /**
     * Deletes a user by ID. Requires the ADMIN role.
     * @param id the ID of the user to delete
     * @return response indicating success
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/user/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable("id") Long id) {
        adminService.deleteUserById(id);
        return ResponseEntity.ok("User deleted successfully.");
    }
    

}
