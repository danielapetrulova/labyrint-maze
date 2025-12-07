package sk.tuke.gamestudio.service;

import org.springframework.data.jpa.repository.JpaRepository;
import sk.tuke.gamestudio.entity.User;

public interface UserRepository extends JpaRepository<User, String> {
    boolean existsByUsername(String username);
    User findByUsernameAndPassword(String username, String password);
}
