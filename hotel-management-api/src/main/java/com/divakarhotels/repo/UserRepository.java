package com.divakarhotels.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.divakarhotels.domain.User;

/**
 * Repository for user persistence and uniqueness lookups.
 */

public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by email address.
     *
     * @param email unique email address
     * @return matching user, when present
     */
    Optional<User> findByEmailIgnoreCase(String email);

    @Query("""
    	    SELECT u
    	    FROM User u
    	    JOIN FETCH u.role
    	    WHERE u.email = :email
    	""")
    	Optional<User> findByEmailWithRole(@Param("email") String email);

    /**
     * Finds a user by phone number.
     *
     * @param phoneNumber unique phone number
     * @return matching user, when present
     */
    Optional<User> findByPhoneNumber(String phoneNumber);

    /**
     * Checks whether an email address is already assigned.
     *
     * @param email unique email address
     * @return true when the email exists
     */
    boolean existsByEmailIgnoreCase(String email);

    /**
     * Checks whether an email address is already assigned.
     *
     * @param email unique email address
     * @return true when the email exists
     */
    boolean existsByEmail(String email);

    /**
     * Checks whether a phone number is already assigned.
     *
     * @param phoneNumber unique phone number
     * @return true when the phone number exists
     */
    boolean existsByPhoneNumber(String phoneNumber);
    
}
