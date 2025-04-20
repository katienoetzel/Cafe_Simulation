/**
 * 
 */
package edu.ncsu.csc326.wolfcafe.dto;

import java.util.Collection;

import edu.ncsu.csc326.wolfcafe.entity.Role;
import jakarta.persistence.CascadeType;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Information for User data transfer.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
	private Long id;
	private String name;
	private String username;
	private String email;
	private String password;
    private Collection<Role> roles;
}
