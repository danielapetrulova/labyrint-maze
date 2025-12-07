package sk.tuke.gamestudio.server.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import sk.tuke.gamestudio.entity.User;
import sk.tuke.gamestudio.service.UserService;

@Controller
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public String register(@RequestParam String username, @RequestParam String password, HttpSession session) {
        boolean success = userService.register(username, password);
        if (!success) {
            return "redirect:/login?registerError=true";
        }

        session.setAttribute("loggedUser", new User(username, password));
        return "redirect:/maze?command=menu"; // ← sem ťa presunie po úspešnej registrácii
    }


    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password, HttpSession session) {
        User user = userService.login(username, password);
        if (user != null) {
            session.setAttribute("loggedUser", user);
            return "redirect:/maze?command=menu";
        } else {
            return "redirect:/login?error=true";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // zruší celú session (vrátane loggedUser a webUI)
        return "redirect:/maze?command=intro"; // ← presmeruje späť na intro obrazovku
    }


    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }
}
