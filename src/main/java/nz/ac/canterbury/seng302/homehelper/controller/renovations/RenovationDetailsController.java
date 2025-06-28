package nz.ac.canterbury.seng302.homehelper.controller.renovations;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.service.*;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.Principal;
import java.util.List;
import java.util.Objects;

/**
 * Controller for the renovation record details page
 * This class links automatically with @link{RenovationRecordService}
 */
@Controller
public class RenovationDetailsController {
    public static final List<String> ICON_LIST = List.of(
            "bolt-solid",
            "broom-solid",
            "faucet-solid",
            "hammer-solid",
            "house-chimney-crack-solid",
            "paint-roller-solid"
    );
    private final TagService tagService;
    private final ValidationService validationService;
    private final ModerationService moderationService;

    Logger logger = LoggerFactory.getLogger(RenovationDetailsController.class);

    private final RenovationRecordService renovationRecordService;
    private final TaskService taskService;
    private final UserService userService;

    @Autowired
    public RenovationDetailsController(RenovationRecordService renovationRecordService, UserService userService,
                                       TaskService taskService, TagService tagService,
                                       ValidationService validationService, ModerationService moderationService) {
        this.renovationRecordService = renovationRecordService;
        this.taskService = taskService;
        this.userService = userService;
        this.tagService = tagService;
        this.validationService = validationService;
        this.moderationService = moderationService;
    }

    /**
     * Gets the details of the renovation record with the associated ID and name and
     * displays the record's details on the page
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @param principal the currently authenticated user.
     * @param renoName Name of the renovation record
     * @param renoId ID of the renovation record
     * @param taskPage Current task page the user is on
     * @return thymeleaf renovationDetailsTemplate
     */
    @GetMapping("/my-renovations/details")
    public String getRenovationDetails(
            @RequestParam(name = "name") String renoName,
            @RequestParam(name = "id") long renoId,
            @RequestParam(name = "task-page", defaultValue = "1") Integer taskPage,
            @RequestParam(name = "search", defaultValue = "false-0--") String search,
            Principal principal,
            Model model) {
        logger.info("GET /my-renovations/details?name={}&id={}&task-page={}", renoName, renoId, taskPage);

        try {
            boolean publicUser = false;
            RenovationRecord record = renovationRecordService.getRecordById(renoId);
            record = (Objects.equals(record.getUserEmail(), principal.getName()) || record.getIsPublic()) ? record : null;
            if (record != null && record.getIsPublic() && !record.getUserEmail().equals(principal.getName())) {
                publicUser = true;
            }

            Slice<Task> taskSlice = taskService.getTaskPages(taskPage, record);
            List<Integer> pages = taskService.getPageList(taskPage, record);

            if ((pages.isEmpty() && taskPage > pages.size() + 1) ||
                    (!pages.isEmpty() && taskPage > pages.get(pages.size() - 1))) {
                throw new NullPointerException("Page number is above the range of available pages");
            }

            model.addAttribute("publicUser", publicUser);
            model.addAttribute("searched", search.split("-", 4)[0]);
            model.addAttribute("searchPage", search.split("-", 4)[1]);
            model.addAttribute("search", ((Objects.equals(search.split("-", 4)[2], "null"))) ? "" : search.split("-", 4)[2]);
            model.addAttribute("searchTags", search.split("-", 4)[3]);
            model.addAttribute("renoName", record.getName());
            model.addAttribute("renoId", record.getId());
            model.addAttribute("renoDescription", record.getDescription());
            model.addAttribute("isPublic", record.getIsPublic());
            model.addAttribute("rooms", record.getRooms());
            model.addAttribute("tasks", taskSlice.getContent());
            model.addAttribute("pages", pages);
            model.addAttribute("taskPage", taskPage);
            model.addAttribute("lastPage", taskService.getNumPages(record));
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            model.addAttribute("icons", ICON_LIST);
            model.addAttribute("tags", record.getTags());
            model.addAttribute("tagNames", "["+String.join("`", tagService.getAllTags().stream().map(Tag::getName).toList())+"]");
            model.addAttribute("userIsOwner", record.getUserEmail().equals(principal.getName()));
            model.addAttribute("showAddTagField", false);
            model.addAttribute("loggedIn", principal != null);

            String email = principal.getName();
            User user = userService.getUser(email);
            if (user.getProfilePicture() != null) {
                model.addAttribute("profileImage", "/profileImages/" + user.getProfilePicture());
            }

            return "renovationDetailsTemplate";
        } catch (IllegalArgumentException | NullPointerException e) {
            logger.warn(e.getMessage());
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            return "error";
        }
    }

    /**
     * Posts the task page number the user has inputted, validates the number
     * then redirects to the corresponding task page
     * @param renoName Name of the renovation record
     * @param renoId ID of the renovation record
     * @param taskPage Current task page the user is on
     * @param pageNumber Task page number the user wants to go to
     * @param principal The currently authenticated user
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @return thymeleaf renovationDetailsTemplate
     */
    @PostMapping("/my-renovations/details")
    public String postTaskPageNumber(
            @RequestParam(name = "name") String renoName,
            @RequestParam(name = "id") long renoId,
            @RequestParam(name = "task-page", defaultValue = "1") Integer taskPage,
            @RequestParam(name = "pageNumber") String pageNumber,
            @RequestParam(name = "search", defaultValue = "false-0--") String search,
            Principal principal,
            Model model) {
        logger.info("POST /my-renovations/details?name={}&id={}&task-page={}", renoName, renoId, taskPage);

        RenovationRecord record = null;
        Slice<Task> taskSlice = null;
        List<Integer> pages = null;
        boolean publicUser = false;

        try {
            record = renovationRecordService.getRecordById(renoId);
            taskSlice = taskService.getTaskPages(taskPage, record);
            pages = taskService.getPageList(taskPage, record);

            record = (Objects.equals(record.getUserEmail(), principal.getName()) || record.getIsPublic()) ? record : null;
            if (record != null && record.getIsPublic() && !record.getUserEmail().equals(principal.getName())) {
                publicUser = true;
            }

            int taskPageNumber = Integer.parseInt(pageNumber);
            if (!(pages.get(0) <= taskPageNumber) || !(taskPageNumber <= pages.get(pages.size() - 1))) {
                throw new IllegalArgumentException();
            }

            return "redirect:/my-renovations/details?name="
                    +new URI(null, null, record.getName(), null).toASCIIString()
                    +"&id="+record.getId()
                    +"&task-page="+pageNumber + "&search="+search;
        } catch (IllegalArgumentException | URISyntaxException e) {
            model.addAttribute("publicUser", publicUser);
            model.addAttribute("searched", search.split("-", 4)[0]);
            model.addAttribute("searchPage", search.split("-", 4)[1]);
            model.addAttribute("search", ((Objects.equals(search.split("-", 4)[2], "null"))) ? "" : search.split("-", 4)[2]);
            model.addAttribute("searchTags", search.split("-", 4)[3]);
            model.addAttribute("renoName", record.getName());
            model.addAttribute("renoId", record.getId());
            model.addAttribute("renoDescription", record.getDescription());
            model.addAttribute("isPublic", record.getIsPublic());
            model.addAttribute("rooms", record.getRooms());
            model.addAttribute("tasks", taskSlice.getContent());
            model.addAttribute("pages", pages);
            model.addAttribute("taskPage", taskPage);
            model.addAttribute("lastPage", taskService.getNumPages(record));
            model.addAttribute("renovationRecords",
                    renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            model.addAttribute("tags", record.getTags());
            model.addAttribute("tagNames", "["+String.join("`", tagService.getAllTags().stream().map(Tag::getName).toList())+"]");
            model.addAttribute("pageNumber", pageNumber);
            model.addAttribute("pageNumberErrorMessage",
                    "The page number is outside the range of available pages.");
            model.addAttribute("search", search);
            model.addAttribute("loggedIn", principal != null);

            String email = principal.getName();
            User user = userService.getUser(email);
            if (user.getProfilePicture() != null) {
                model.addAttribute("profileImage", "/profileImages/" + user.getProfilePicture());
            }

            return "renovationDetailsTemplate";
        } catch (NullPointerException e) {
            logger.warn(e.getMessage());
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            return "error";
        }
    }

    /**
     * Posts the value of the public status checkbox in the renovation details page
     * and sets this value to the public status attribute of the renovation record
     * @param renoId ID of the renovation record that will have its public status changed
     * @param isPublic Boolean value that the record's public status will be set to
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @param principal the users authentication
     * @param request link requester to find the prev link
     * @return thymeleaf template
     */
    @PostMapping("/my-renovations/details/update-public-status")
    public String updatePublicStatus(
            @RequestParam(name = "id") long renoId,
            @RequestParam(name = "public") boolean isPublic,
            Model model,
            Principal principal,
            HttpServletRequest request) {
        logger.info("POST /my-renovations/details/update-public-status");

        try {
            RenovationRecord record = renovationRecordService.getRecordById(renoId);
            record = Objects.equals(record.getUserEmail(), principal.getName()) ? record : null;

            renovationRecordService.editRenovationRecordPublicStatus(record, isPublic);
            return "redirect:" + request.getHeader("Referer");
        } catch (NullPointerException e) {
            logger.warn(e.getMessage());
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            return "error";
        }
    }

    /**
     * This post is used to update an icon of a task. After the icon is updated then
     * the user is sent back to the page they were on.
     * @param id the renovation that has the task. the task is not updated if the
     *               task does not belong to this reno.
     * @param taskId the id of the task.
     * @param selectedIcon string representing the html icon class
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @param principal the users authentication
     * @param request link requester to find the prev link
     * @return thymeleaf template
     */
    @PostMapping("/my-renovations/details/update-icon")
    public String updateTaskIcon(
            @RequestParam(name = "id") long id,
            @RequestParam("taskId") Long taskId,
            @RequestParam("selectedIcon") String selectedIcon,
            Principal principal,
            Model model,
            HttpServletRequest request) {
        logger.info("POST /my-renovations/details/update-icon?id="+id+"&taskId="+taskId+"&selectedIcon="+selectedIcon);

        try {
            RenovationRecord record = renovationRecordService.getRecordById(id);
            record = Objects.equals(record.getUserEmail(), principal.getName()) ? record : null;

            if (record.getTasks().stream().filter(t -> Objects.equals(t.getId(), taskId)).findFirst().orElse(null) == null) {
                throw new NullPointerException("No task found with id " + taskId);
            }

            selectedIcon = selectedIcon.isEmpty() ? "" : selectedIcon.substring(1);
            taskService.editIcon(taskId, selectedIcon.isEmpty() ? null : selectedIcon);

            return "redirect:" + request.getHeader("Referer");
        } catch (NullPointerException e) {
            logger.warn(e.getMessage());
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            return "error";
        }
    }

    /**
     * This post is used to add a tag to a renovation record. After the tag is added then
     * the user is sent back to the page they were on.
     * @param id the renovation that has the task.
     * @param tagName the name of the tag
     * @param principal the users authentication
     * @param model (map-like) representation of data to be used in thymeleaf display
     * @param request link requester to find the prev link
     * @return thymleaf template
     */
    @PostMapping("/my-renovations/details/add-tag")
    public String addTag(@RequestParam(name = "id") long id,
                         @RequestParam(name = "newTag") String tagName,
                         @RequestParam(name = "task-page", defaultValue = "1") Integer taskPage,
                         @RequestParam(name = "search", required = false) String search,
                         Principal principal,
                         Model model,
                         HttpServletRequest request) {
        logger.info("POST /my-renovations/details/add-tag");
        boolean showAddTagField = false;
        try {
            RenovationRecord record = renovationRecordService.getRecordById(id);
            String tagsErrors = validationService.tagErrors(record, tagName.toLowerCase());

            if (!tagsErrors.isEmpty()) {
                showAddTagField = true;
                throw new IllegalArgumentException(tagsErrors);
            } else if (moderationService.isProfanity(tagName.toLowerCase())) {
                showAddTagField = true;
                throw new IllegalArgumentException("Profanity error");
            }

            if (!record.getUserEmail().equals(principal.getName())) {
                return "redirect:" + request.getHeader("Referer");
            }
            Tag oldTag = tagService.getTagByName(tagName.toLowerCase());
            if (oldTag != null) {
                oldTag.addRenovationRecord(record);
                tagService.addTag(oldTag);
                renovationRecordService.editRenovationRecordTags(record, oldTag);
            } else {
                Tag tag = new Tag(tagName.toLowerCase());
                record.addTag(tag);
                tag.addRenovationRecord(record);
                tagService.addTag(tag);
            }

            return "redirect:/my-renovations/details?name="
                    +new URI(null, null, record.getName(), null).toASCIIString()
                    +"&id="+record.getId()
                    +"&task-page="+taskPage + "&search=" + search;
        } catch (IllegalArgumentException | URISyntaxException e) {
            RenovationRecord record = renovationRecordService.getRecordById(id);
            record = Objects.equals(record.getUserEmail(), principal.getName()) ? record : null;
            Slice<Task> taskSlice = taskService.getTaskPages(taskPage, record);
            List<Integer> pages = taskService.getPageList(taskPage, record);

            if ((pages.isEmpty() && taskPage > pages.size() + 1) ||
                    (!pages.isEmpty() && taskPage > pages.get(pages.size() - 1))) {
                throw new NullPointerException("Page number is above the range of available pages");
            }
            logger.info("{}", e.getMessage());
            tagService.setTagErrorMessages(model, e.getMessage());

            if (Objects.equals(e.getMessage(), "Profanity error")) {
                model.addAttribute("tagErrorMessage", "Tag is not following the system language standards.");
                model.addAttribute("showAddTagField", true);

            }

            model.addAttribute("renoName", record.getName());
            model.addAttribute("renoId", record.getId());
            model.addAttribute("renoDescription", record.getDescription());
            model.addAttribute("isPublic", record.getIsPublic());
            model.addAttribute("rooms", record.getRooms());
            model.addAttribute("tasks", taskSlice.getContent());
            model.addAttribute("pages", pages);
            model.addAttribute("taskPage", taskPage);
            model.addAttribute("lastPage", taskService.getNumPages(record));
            model.addAttribute("renovationRecords", renovationRecordService.getRenovationRecordsByOwner(principal.getName()));
            model.addAttribute("icons", ICON_LIST);
            model.addAttribute("tags", record.getTags());
            model.addAttribute("tagName", tagName);
            model.addAttribute("showAddTagField", showAddTagField);
            model.addAttribute("searched", search.split("-", 4)[0]);
            model.addAttribute("searchPage", search.split("-", 4)[1]);
            model.addAttribute("search", ((Objects.equals(search.split("-", 4)[2], "null"))) ? "" : search.split("-", 4)[2]);
            model.addAttribute("searchTags", search.split("-", 4)[3]);
            model.addAttribute("tagNames", "["+String.join("`", tagService.getAllTags().stream().map(Tag::getName).toList())+"]");
            model.addAttribute("userIsOwner", record.getUserEmail().equals(principal.getName()));
            model.addAttribute("loggedIn", principal != null);


            String email = principal.getName();
            model.addAttribute("publicUser", !Objects.equals(record.getUserEmail(), email));
            User user = userService.getUser(email);
            if (user.getProfilePicture() != null) {
                model.addAttribute("profileImage", "/profileImages/" + user.getProfilePicture());
            }

            return "renovationDetailsTemplate";
        } catch (IOException e) {
            return "error";
        }
    }

    /**
     * Used to remove tags from renovation records. this only actually removes the tag if you are the owner.
     * regardless of the owner you are redirected back to the page you came from.
     * @param id of the record to be updated.
     * @param tagName name of tag to be removed.
     * @param principal user details of logged-in user.
     * @param request HttpServletRequest of session.
     * @return the redirect back to the users last page.
     */
    @PostMapping("/my-renovations/details/remove-tag")
    public String removeTag(@RequestParam(name = "id") long id,
                         @RequestParam(name = "tagNameRemove") String tagName,
                         Principal principal,
                         HttpServletRequest request) {
        logger.info("POST /my-renovations/details/remove-tag");
        RenovationRecord record = renovationRecordService.getRecordById(id);
        if (record.getUserEmail().equals(principal.getName())) {
            Tag tag = tagService.getTagByName(tagName.toLowerCase());
            if (tag != null) {
                tag.getRenovationRecords().remove(record);
                record.getTags().remove(tag);
                if (tag.getRenovationRecords().isEmpty()) {
                    tagService.deleteTag(tag);
                } else {
                    tagService.addTag(tag);
                }
                renovationRecordService.addRenovationRecord(record);
            }
        }
        return "redirect:" + request.getHeader("Referer");
    }
}