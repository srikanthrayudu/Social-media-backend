package com.pm.contentviewertesting.dashboard;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller for the main dashboard views.
 * Serves the HTML pages for the analysis dashboard.
 */
@Controller
public class DashboardController {

    @GetMapping("/")
    public String index() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("title", "Feed Analysis Dashboard");
        return "dashboard";
    }

    @GetMapping("/flow")
    public String flow(Model model) {
        model.addAttribute("title", "Feed Generation Flow");
        return "flow";
    }

    @GetMapping("/analytics")
    public String analytics(Model model) {
        model.addAttribute("title", "Feed Analytics");
        return "analytics";
    }

    @GetMapping("/architecture")
    public String architecture(Model model) {
        model.addAttribute("title", "System Architecture");
        return "architecture";
    }

    @GetMapping("/accuracy")
    public String accuracy(Model model) {
        model.addAttribute("title", "Feed Accuracy Analysis");
        return "accuracy";
    }
}

