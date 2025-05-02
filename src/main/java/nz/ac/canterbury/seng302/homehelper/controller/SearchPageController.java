package nz.ac.canterbury.seng302.homehelper.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class SearchPageController {

    @GetMapping("/search")
    public String getSearchPage(@RequestParam(name = "searchString", required = false) String searchString,
                                @RequestParam(name = "searchTags", required = false) List<String> searchTags,
                                Model model) {
        return "searchPageTemplate";
    }

    @PostMapping("/search")
    public String postSearchPage(@RequestParam(name = "searchString", required = false) String searchString,
                                 @RequestParam(name = "searchTags", required = false) List<String> searchTags,
                                 Model model) {
        if (searchString == null) {
            searchString = "";
        }
        return "redirect:./search-results?searchString=" + searchString;
    }

    @GetMapping("/search-results")
    public String getSearchResults(@RequestParam(name = "searchString", required = false) String searchString,
                                   @RequestParam(name = "searchTags", required = false) List<String> searchTags,
                                   Model model) {
        if (searchString == null) {
            searchString = "";
        }
        model.addAttribute("searchString", searchString);
        return "searchResultsTemplate";
    }
}
