package edu.ncsu.csc326.wolfcafe.config;

/**
 * Defines user roles for WolfCafe
 */
public class Roles {

    /** Admin role name */
    public static final String ROLE_ADMIN = "ROLE_ADMIN";

    /**
     * Defines all roles in the system, EXCEPT for the Admin role.
     */
    public enum UserRoles {

        /** Chef for WolfCafe */
        ROLE_CHEF,
        /** Inventory manager for WolfCafe */
        ROLE_MANAGER,
        /** Customer for WolfCafe */
        ROLE_CUSTOMER

    }

}
