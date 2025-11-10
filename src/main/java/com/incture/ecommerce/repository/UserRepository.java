package com.incture.ecommerce.repository;
import org.springframework.context.annotation.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.incture.ecommerce.entity.User;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);    
    Boolean existsByEmail(String email);    
    List<User> findByRole(com.incture.ecommerce.enums.Role role);    
    List<User> findByIsActive(Boolean isActive);    
    Optional<User> findByEmailAndIsActive(String email, Boolean isActive);
    
}