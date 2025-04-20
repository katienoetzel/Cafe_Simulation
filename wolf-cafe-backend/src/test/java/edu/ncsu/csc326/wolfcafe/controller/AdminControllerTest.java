/**
 *
 */
package edu.ncsu.csc326.wolfcafe.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Collection;
import java.util.HashSet;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import edu.ncsu.csc326.wolfcafe.TestUtils;
import edu.ncsu.csc326.wolfcafe.config.Roles.UserRoles;
import edu.ncsu.csc326.wolfcafe.dto.RegisterDto;
import edu.ncsu.csc326.wolfcafe.dto.UserDto;
import edu.ncsu.csc326.wolfcafe.entity.Role;
import edu.ncsu.csc326.wolfcafe.entity.User;
import edu.ncsu.csc326.wolfcafe.mapper.UserMapper;
import edu.ncsu.csc326.wolfcafe.repository.RoleRepository;
import edu.ncsu.csc326.wolfcafe.repository.UserRepository;

/**
 * Tests for AdminController.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AdminControllerTest {

    @Value ( "${app.admin-user-password}" )
    private String         adminUserPassword;

    @Autowired
    private MockMvc        mvc;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RoleRepository roleRepository;

    /**
     * Test method for
     * {@link edu.ncsu.csc326.wolfcafe.controller.AdminController#createStaff(edu.ncsu.csc326.wolfcafe.dto.RegisterDto)}.
     */
    @Test
    @Transactional
    @WithMockUser ( username = "admin", roles = "ADMIN" )
    void testCreateStaff () throws Exception {
        final RegisterDto newStaff = new RegisterDto( "Test Staff", "staffuser", "staff@ex.com", "pass",
                UserRoles.ROLE_CHEF );

        mvc.perform( post( "/api/admin/staff" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( newStaff ) ) ).andExpect( status().isCreated() )
                .andExpect( content().string( "User registered successfully." ) );
    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.wolfcafe.controller.AdminController#getStaff()}.
     *
     * @throws Exception
     */
    @Test
    @Transactional
    @WithMockUser ( username = "admin", roles = "ADMIN" )
    void testGetStaff () throws Exception {
        final RegisterDto registerDto = new RegisterDto( "Staff Member", "staff2", "staff2@ex.com", "pass",
                UserRoles.ROLE_CHEF );

        mvc.perform( post( "/api/admin/staff" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( registerDto ) ) ).andExpect( status().isCreated() );

        mvc.perform( get( "/api/admin/staff" ) ).andExpect( status().isOk() ).andExpect( jsonPath( "$" ).isArray() )
                .andReturn();

    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.wolfcafe.controller.AdminController#getCustomers()}.
     */
    @Test
    @Transactional
    @WithMockUser ( username = "admin", roles = "ADMIN" )
    void testGetCustomers () throws Exception {
        final RegisterDto registerDto = new RegisterDto( "Customer", "cust1", "cust1@ex.com", "pass",
                UserRoles.ROLE_CUSTOMER );

        mvc.perform( post( "/api/auth/register" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( registerDto ) ) ).andExpect( status().isCreated() );

        mvc.perform( get( "/api/admin/customers" ) ).andExpect( status().isOk() )
                .andExpect( jsonPath( "$" ).isArray() );
    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.wolfcafe.controller.AdminController#editUser(edu.ncsu.csc326.wolfcafe.dto.UserDto)}.
     */
    @Test
    @Transactional
    @WithMockUser ( username = "admin", roles = "ADMIN" )
    void testEditUser () throws Exception {
        final RegisterDto registerDto = new RegisterDto( "Old Name", "edituser", "edit@example.com", "pass",
                UserRoles.ROLE_CHEF );

        mvc.perform( post( "/api/admin/staff" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( registerDto ) ) ).andExpect( status().isCreated() );

        // Get the created user directly from DB
        final User user = userRepository.findByUsername( "edituser" )
                .orElseThrow( () -> new AssertionError( "User not found in repository" ) );

        // Create UserDto for update
        final UserDto updatedUser = new UserDto();
        updatedUser.setId( user.getId() );
        updatedUser.setUsername( user.getUsername() );
        updatedUser.setName( "New Name" );
        updatedUser.setEmail( user.getEmail() );
        updatedUser.setPassword( "pass" );
        final Collection<Role> roles = new HashSet<Role>();
		roles.add(roleRepository.findByName("ROLE_CHEF"));
        updatedUser.setRoles(roles);

        mvc.perform( put( "/api/admin/user" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( UserMapper.mapToUser( updatedUser ) ) ) ).andExpect( status().isOk() )
                .andExpect( jsonPath( "$.name" ).value( "New Name" ) );
    }

    /**
     * Test method for
     * {@link edu.ncsu.csc326.wolfcafe.controller.AdminController#deleteUser(java.lang.Long)}.
     */
    @Test
    @Transactional
    @WithMockUser ( username = "admin", roles = "ADMIN" )
    void testDeleteUser () throws Exception {
        final RegisterDto registerDto = new RegisterDto( "user name", "deleteuser", "deleteuser@ex.com", "pass",
                UserRoles.ROLE_MANAGER );

        mvc.perform( post( "/api/admin/staff" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( registerDto ) ) ).andExpect( status().isCreated() );

        final User user = userRepository.findByUsername( "deleteuser" )
                .orElseThrow( () -> new AssertionError( "User not found in repository" ) );

        mvc.perform( delete( "/api/admin/user/{id}", user.getId() ) ).andExpect( status().isOk() )
                .andExpect( content().string( "User deleted successfully." ) );

        final Optional<User> deletedUser = userRepository.findById( user.getId() );
        assertFalse( deletedUser.isPresent(), "User should be deleted" );
    }

}
