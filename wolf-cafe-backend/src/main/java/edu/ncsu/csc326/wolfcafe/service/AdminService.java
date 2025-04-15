/**
 * 
 */
package edu.ncsu.csc326.wolfcafe.service;

import edu.ncsu.csc326.wolfcafe.dto.RegisterDto;
import edu.ncsu.csc326.wolfcafe.dto.UserDto;

/**
 * Admin service for create/edit/delete customers/staff
 */
public interface AdminService {

    /**
     * Creates new staff.
     * @param registerDto new user info
     * @return success or failure message
     */
    String createStaff(RegisterDto registerDto);
    
    /**
     * Edits existing customer/staff user.
     * @param userDto edited user info
     * @return modified userDto
     */
    UserDto editUser(UserDto userDto);
    
    /**
     * Deletes the given user by id
     * @param id id of user to delete
     */
    void deleteUserById(Long id);
}
