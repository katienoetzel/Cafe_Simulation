package edu.ncsu.csc326.wolfcafe.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Exception for WolfCafe API calls.
 */
@Getter
@AllArgsConstructor
public class WolfCafeAPIException extends RuntimeException {
    
	public WolfCafeAPIException(HttpStatus badRequest, String string) {
		// TODO Auto-generated constructor stub
	}
	private static final long serialVersionUID = 1L;
	private HttpStatus status;
    private String message;
}
