package nz.ac.canterbury.seng302.homehelper.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class SearchPageController {

    /**
     * Handles the get request for the search page.
     * @param searchString the user search.
     * @param searchTags the user search tags.
     * @param model the data for the template to display
     * @return the search results template.
     */
    @GetMapping("/search")
    public String getSearchPage(@RequestParam(name = "searchString", required = false) String searchString,
                                @RequestParam(name = "searchTags", required = false) List<String> searchTags,
                                Model model) {
        model.addAttribute("searchString", searchString);
        return "searchResultsTemplate";
    }

    /**
     * Allows for the searching of renovations using the user inputs as the search queries.
     * @param searchString the user defined string to search by.
     * @param searchTags the user defined tags to search by.
     * @param model the data to display on the template.
     * @return redirect to the search results with user search queries as the parameters.
     */
    @PostMapping("/search")
    public String postSearchPage(@RequestParam(name = "searchString", required = false) String searchString,
                                 @RequestParam(name = "searchTags", required = false) List<String> searchTags,
                                 Model model) {
        if (searchString == null) {
            searchString = "";
        }
        return "redirect:./search?searchString=" + searchString;
    }

}
