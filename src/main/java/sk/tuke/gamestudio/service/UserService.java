package sk.tuke.gamestudio.service;

import org.springframework.context.annotation.Bean;
import sk.tuke.gamestudio.entity.User;


public interface UserService {
    boolean register(String username, String password);
    User login(String username, String password);
}
