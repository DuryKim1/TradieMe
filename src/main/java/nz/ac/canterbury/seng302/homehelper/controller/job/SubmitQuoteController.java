package nz.ac.canterbury.seng302.homehelper.controller.job;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class SubmitQuoteController {
    @GetMapping("/submit-quote")
    public String getSubmitQuoteForm() {
        return "submitQuoteTemplate";
    }

    @PostMapping("/submit-quote")
    public String postSubmitQuoteForm() {
        return "submitQuoteTemplate";
    }
}
