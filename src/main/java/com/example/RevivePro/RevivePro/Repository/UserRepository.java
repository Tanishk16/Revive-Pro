package com.example.RevivePro.RevivePro.Repository;

import com.example.RevivePro.RevivePro.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<Users, Long> {

    // custom method to find a user by username
    Optional<Users> findByUsername(String username);


    // custom method to find a user by emailId
    Optional<Users> findByEmail(String email);

}
