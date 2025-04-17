/**
 *
 */
package edu.ncsu.csc326.wolfcafe.service;

import java.util.List;

import edu.ncsu.csc326.wolfcafe.dto.RegisterDto;
import edu.ncsu.csc326.wolfcafe.dto.UserDto;

/**
 * Admin service for create/edit/delete customers/staff
 */
public interface AdminService {

    /**
     * Creates new staff.
     *
     * @param registerDto
     *            new user info
     * @return success or failure message
     */
    String createStaff ( RegisterDto registerDto );

    /**
     * Gets all staff users.
     *
     * @return a list of staff users
     */
    List<UserDto> getStaff ();

    /**
     * Gets all customer users.
     *
     * @return a list of staff users
     */
    List<UserDto> getCustomers ();

    /**
     * Edits existing customer/staff user.
     *
     * @param userDto
     *            edited user info
     * @return modified userDto
     */
    UserDto editUser ( UserDto userDto );

    /**
     * Deletes the given user by id
     *
     * @param id
     *            id of user to delete
     */
    void deleteUserById ( Long id );
}
