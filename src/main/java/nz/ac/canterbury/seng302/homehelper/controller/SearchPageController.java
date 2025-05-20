package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.security.Principal;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

@Controller
public class SearchPageController {
    Logger logger = LoggerFactory.getLogger(SearchPageController.class);
    private final RenovationRecordService renovationRecordService;
    private final UserService userService;
    private final TagService tagService;

    @Autowired
    public SearchPageController(RenovationRecordService renovationRecordService, UserService userService,
                                TagService tagService) {
        this.renovationRecordService = renovationRecordService;
        this.userService = userService;
        this.tagService = tagService;
    }

    /**
     * Handles the get request for the search page.
     * @param searchString the user search.
     * @param searchTags the string of search tags in the search bar
     * @param resultsPage the current page number of the search results page
     * @param model the data for the template to display
     * @param principal the currently authenticated user.
     * @return the search results template.
     */
    @GetMapping("/search")
    public String getSearchPage(@RequestParam(name = "searchString", required = false) String searchString,
                                @RequestParam(name = "searchTags", required = false, defaultValue = "") String searchTags,
                                @RequestParam(name = "results-page", defaultValue = "1") Integer resultsPage,
                                @RequestParam(name = "clearSearch", required = false, defaultValue = "false") boolean clearSearch,
                                Model model,
                                Principal principal) {
        logger.info("GET /search?searchString={}&searchTags={}", searchString, searchTags);
        if (clearSearch) {
            searchString = "";
        }
        List<RenovationRecord> results = new ArrayList<>();
        List<String> tagList = (searchTags == null || searchTags.isEmpty()) ? new ArrayList<String>() : Arrays.asList(searchTags.split(";"));

        results = renovationRecordService.getMatchingRenovationRecords(searchString, principal.getName(), tagList)
                .stream()
//                .filter(RenovationRecord::getIsPublic)
                .sorted(Comparator.comparing(RenovationRecord::getCreatedTimestamp).reversed())
                .toList();

        List<Integer> pages = renovationRecordService.getPageList(resultsPage, results);
        List<RenovationRecord> paginatedResults = renovationRecordService.getRenovationRecordPages(resultsPage, results);

        model.addAttribute("loggedIn", principal != null);
        model.addAttribute("searchString", searchString);
        model.addAttribute("searchTags", searchTags);
        model.addAttribute("tagNames", "["+String.join("`", tagService.getAllTags()
                .stream().map(Tag::getName).toList())+"]");
        model.addAttribute("results", paginatedResults);
        model.addAttribute("pages", pages);
        model.addAttribute("searchPage", resultsPage);
        model.addAttribute("lastPage", renovationRecordService.getNumPages(results));
        model.addAttribute("onSearchPage", true);

        if (principal != null) {
            User user = userService.getUser(principal.getName());
            if (user != null && user.getVerificationCode() != null) {
                return "redirect:/registration-code";
            }

            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            if (user != null && user.getProfilePicture() != null) {
                model.addAttribute("profileImage", "/profileImages/" + user.getProfilePicture());
            }
        }
        return "searchResultsTemplate";
    }

    /**
     * Allows for the searching of renovations using the user inputs as the search queries.
     * @param searchString the user defined string to search by.
     * @param searchTags the user defined tags to search by
     * @return redirect to the search results with user search queries as the parameters.
     */
    @PostMapping("/search")
    public String postSearchPage(@RequestParam(name = "searchString", required = false) String searchString,
                                 @RequestParam(name = "searchTags") String searchTags) {
        logger.info("POST /search?searchString={}&searchTags={}", searchString, searchTags);

        if (searchString == null) {
            searchString = "";
        }

        String searchEncode = URLEncoder.encode(searchString, StandardCharsets.UTF_8);
        String tagsEncode = URLEncoder.encode(searchTags, StandardCharsets.UTF_8);
        return "redirect:./search?searchString=" + searchEncode + "&searchTags=" + tagsEncode;
    }

    /**
     * Swaps the page around based on user input from a button or a text box
     * @param searchString the user defined string to search by
     * @param searchTags the user defined tags to search by
     * @param resultsPage the current page the user is on
     * @param pageNumber the page number of the page the user wants to go to
     * @param principal the currently authenticated user
     * @param model the data for the template to display
     * @return
     */
    @PostMapping("/search-page-number")
    public String postSearchPageNumber(
            @RequestParam(name = "searchString", required = false) String searchString,
            @RequestParam(name = "searchTags") String searchTags,
            @RequestParam(name = "results-page", defaultValue = "1") Integer resultsPage,
            @RequestParam(name = "pageNumber") String pageNumber,
            Principal principal,
            Model model) {
        logger.info("POST /search-page-number");

        List<RenovationRecord> results;
        List<String> tagList = (searchTags == null || searchTags.isEmpty()) ? new ArrayList<String>() : Arrays.asList(searchTags.split(";"));
        results = renovationRecordService.getMatchingRenovationRecords(searchString, principal.getName(), tagList)
                .stream()
                .filter(RenovationRecord::getIsPublic)
                .sorted(Comparator.comparing(RenovationRecord::getCreatedTimestamp).reversed())
                .toList();

        List<Integer> pages = renovationRecordService.getPageList(resultsPage, results);
        List<RenovationRecord> paginatedResults = renovationRecordService.getRenovationRecordPages(resultsPage, results);

        try {
            int searchPageNumber = Integer.parseInt(pageNumber);
            if (!(pages.get(0) <= searchPageNumber) || !(searchPageNumber-1 <= pages.get(pages.size() - 1))) {
                throw new IllegalArgumentException();
            }

            String searchEncode = URLEncoder.encode(searchString, StandardCharsets.UTF_8);
            return "redirect:./search?searchString=" + searchEncode + "&searchTags=" + searchTags + "&results-page=" + pageNumber;
        } catch (IllegalArgumentException e) {
            model.addAttribute("loggedIn", principal != null);
            model.addAttribute("searchString", searchString);
            model.addAttribute("searchTags", searchTags);
            model.addAttribute("results", paginatedResults);
            model.addAttribute("pages", pages);
            model.addAttribute("searchPage", resultsPage);
            model.addAttribute("lastPage", renovationRecordService.getNumPages(results));
            model.addAttribute("pageNumber", pageNumber);
            model.addAttribute("pageNumberErrorMessage",
                    "The page number is outside the range of available pages.");
            return "searchResultsTemplate";
        }
    }

    /**
     * Posts the name of a tag being added to the search bar and adds it to the list of search tags
     * @param searchString the user defined string to search by
     * @param searchTags the string of search tags in the search bar
     * @param resultsPage the current page number of the search results page
     * @param tagName name of tag being added
     * @param model the data for the template to display
     * @param principal the currently authenticated user.
     * @return redirect to the search page
     */
    @PostMapping("/search-add-tag")
    public String postSearchTag(@RequestParam(name = "searchString", required = false) String searchString,
                                @RequestParam(name = "searchTags") String searchTags,
                                @RequestParam(name = "results-page", defaultValue = "1") Integer resultsPage,
                                @RequestParam(name = "newTag") String tagName,
                                Model model,
                                Principal principal) {
        logger.info("POST /search-add-tag");

        try {
            if (searchTags == null || searchTags.isEmpty()) {
                searchTags = tagName;
            } else if (searchTags.contains(tagName)) {
                throw new IllegalArgumentException("There is already a tag with that name.");
            } else {
                List<String> tagList = (searchTags == null || searchTags.isEmpty()) ? new ArrayList<String>() : Arrays.asList(searchTags.split(";"));
                if (tagList.size() == 5) {
                    throw new IllegalArgumentException("Cannot search for more than 5 tags at once.");
                }
                searchTags += ";" + tagName;
            }

            if (searchString == null || searchString.isEmpty()) {
                searchString = "";
            }
            String searchEncode = URLEncoder.encode(searchString, StandardCharsets.UTF_8);
            logger.info("Redirecting with searchString='{}'", searchString);
            return "redirect:./search?searchString=" + searchEncode + "&searchTags=" + searchTags + "&results-page=" + resultsPage + "&clearSearch=true";
        } catch (IllegalArgumentException e) {
            List<RenovationRecord> results = new ArrayList<>();
            List<String> tagList = (searchTags == null || searchTags.isEmpty()) ? new ArrayList<String>() : Arrays.asList(searchTags.split(";"));
            results = renovationRecordService.getMatchingRenovationRecords(searchString, principal.getName(), tagList)
                    .stream()
//                    .filter(RenovationRecord::getIsPublic)
                    .sorted(Comparator.comparing(RenovationRecord::getCreatedTimestamp).reversed())
                    .toList();


            List<Integer> pages = renovationRecordService.getPageList(resultsPage, results);
            List<RenovationRecord> paginatedResults = renovationRecordService.getRenovationRecordPages(resultsPage, results);

            model.addAttribute("loggedIn", principal != null);
            model.addAttribute("searchString", searchString);
            model.addAttribute("searchTags", searchTags);
            model.addAttribute("tagNames", "["+String.join("`", tagService.getAllTags()
                    .stream().map(Tag::getName).toList())+"]");
            model.addAttribute("results", paginatedResults);
            model.addAttribute("pages", pages);
            model.addAttribute("searchPage", resultsPage);
            model.addAttribute("lastPage", renovationRecordService.getNumPages(results));
            model.addAttribute("onSearchPage", true);
            model.addAttribute("tagErrorMessage", e.getMessage());

            if (principal != null) {
                User user = userService.getUser(principal.getName());
                if (user != null && user.getVerificationCode() != null) {
                    return "redirect:/registration-code";
                }

                model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
                if (user != null && user.getProfilePicture() != null) {
                    model.addAttribute("profileImage", "/profileImages/" + user.getProfilePicture());
                }
            }

            return "searchResultsTemplate";
        }
    }

    /**
     * Posts the name of a tag wanting to be deleted from the search bar and removes it from the list of search tags
     * @param searchString the user defined string to search by
     * @param searchTags the string of search tags in the search bar
     * @param resultsPage the current page number of the search results page
     * @param tagName name of tag being removed
     * @return redirect to the search page
     */
    @PostMapping("/search-remove-tag")
    public String postRemoveSearchTag(@RequestParam(name = "searchString", required = false) String searchString,
                                      @RequestParam(name = "searchTags") String searchTags,
                                      @RequestParam(name = "results-page", defaultValue = "1") Integer resultsPage,
                                      @RequestParam(name = "tag") String tagName) {
        logger.info("POST /search-remove-tag");

        List<String> searchTagsSplit = new ArrayList<>(Arrays.asList(searchTags.split(";")));
        searchTagsSplit.remove(tagName);
        searchTags = String.join(";", searchTagsSplit);

        String searchEncode = URLEncoder.encode(searchString, StandardCharsets.UTF_8);
        return "redirect:./search?searchString=" + searchEncode + "&searchTags=" + searchTags + "&results-page=" + resultsPage + "&clearSearch=false";
    }
}
