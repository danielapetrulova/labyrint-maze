package sk.tuke.gamestudio.server.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.bind.annotation.SessionAttributes;
import sk.tuke.gamestudio.entity.Comment;
import sk.tuke.gamestudio.entity.Rating;
import sk.tuke.gamestudio.game.maze.webui.MazeWebUI;
import sk.tuke.gamestudio.service.CommentService;
import sk.tuke.gamestudio.service.RatingService;
import sk.tuke.gamestudio.service.ScoreService;

import java.util.Date;

@Controller
@SessionAttributes("webUI")
public class MazeController {

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private RatingService ratingService;

    @Autowired
    private CommentService commentService;

    // Inicializácia MazeWebUI len raz pre session
    @ModelAttribute("webUI")
    public MazeWebUI mazeWebUI() {
        return new MazeWebUI(scoreService, ratingService, commentService);
    }

    // Spracovanie GET požiadaviek (napr. pohyb, menu, štart, atď.)
    @GetMapping("/maze")
    public String maze(@RequestParam(value = "command", required = false) String command,
                       @RequestParam(value = "value", required = false) String value,
                       @ModelAttribute("webUI") MazeWebUI webUI,
                       Model model,
                       HttpSession session) {

        // 🔐 Nastav aktuálne prihláseného používateľa
        webUI.setLoggedUser((sk.tuke.gamestudio.entity.User) session.getAttribute("loggedUser"));

        webUI.processCommand(command, value);
        model.addAttribute("webUI", webUI);
        return "maze";
    }


    // Spracovanie POST formulára pre hodnotenie a komentár
    @PostMapping("/maze/postgame")
    public String postGame(@RequestParam("rating") int rating,
                           @RequestParam(value = "comment", required = false) String comment,
                           @ModelAttribute("webUI") MazeWebUI webUI) {

        String playerName = webUI.getPlayerName();

        if (playerName != null) {
            // Uloženie hodnotenia
            ratingService.setRating(new Rating("Labyrint", playerName, rating, new Date()));

            // Uloženie komentára, ak nie je prázdny
            if (comment != null && !comment.trim().isEmpty()) {
                commentService.addComment(new Comment("Labyrint", playerName, comment.trim(), new Date()));
            }

            // Aktualizácia údajov v UI
            webUI.refreshData();
            webUI.setInfoToShow("menu");
        }

        return "redirect:/maze";
    }

    @GetMapping("/maze/time")
    @ResponseBody
    public String currentTime(@ModelAttribute("webUI") MazeWebUI webUI) {
        return webUI.getTimeText();
    }


}

