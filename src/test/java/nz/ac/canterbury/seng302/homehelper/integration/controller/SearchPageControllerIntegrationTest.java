package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.SearchPageController;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import java.security.Principal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
public class SearchPageControllerIntegrationTest {
    @SpyBean
    private RenovationRecordService renovationRecordService;
    @MockBean
    private RenovationRecordRepository renovationRecordRepository;
    @SpyBean
    private UserService userService;
    @MockBean
    private UserRepository userRepository;
    @SpyBean
    private TagService tagService;
    @MockBean
    private TagRepository tagRepository;
    @Autowired
    private SearchPageController searchPageController;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private MockMvc mockMvc;
    private Principal authentication;

    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(searchPageController).build();
        User testUser = new User("Jane", "Doe", "jane@example.com", passwordEncoder.encode("P4$$word"),
                null, userService.generateValidationCode());
        testUser.grantAuthority("ROLE_USER");
        authentication = new UsernamePasswordAuthenticationToken(testUser.getEmail(), null, testUser.getAuthorities());
    }

    @Test
    public void getSearchPageNoSearch() throws Exception {
        mockMvc.perform(get("/search")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(view().name("searchResultsTemplate"))
                .andExpect(model().attributeDoesNotExist("searchString"));
    }

    @Test
    public void getSearchPageStringSearch() throws Exception {
        mockMvc.perform(get("/search")
                    .param("searchString", "test")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(view().name("searchResultsTemplate"))
                .andExpect(model().attribute("searchString", "test"));
    }

    @Test
    public void postSearch() throws Exception {
        mockMvc.perform(post("/search")
                .param("searchString", "test"))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:./search?searchString=test"));
    }

    @Test
    public void userInputtedPage_ValidInput() throws Exception {
        Mockito.when(renovationRecordService.getPageList(any(), any(List.class))).thenReturn(List.of(1, 2, 3, 4));
        mockMvc.perform(post("/search-page-number")
                    .param("pageNumber", "3")
                    .param("searchString", "")
                        .principal(authentication))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:./search?searchString=&results-page=3"));
    }

    @Test
    public void userInputtedPage_InvalidInput() throws Exception {
        Mockito.when(renovationRecordService.getPageList(any(), any(List.class))).thenReturn(List.of(1, 2, 3, 4));
        mockMvc.perform(post("/search-page-number")
                .param("pageNumber", "5")
                .param("searchString", "test")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(view().name("searchResultsTemplate"))
                .andExpect(model().attribute("searchString", "test"))
                .andExpect(model().attribute("pageNumberErrorMessage", "The page number is outside the range of available pages."))
                .andExpect(model().attribute("pageNumber", "5"));

    }

    @Test
    public void postSearchTag_TagNameProvided_TagNameAddedToSearchTags() throws Exception {
        mockMvc.perform(post("/search-add-tag")
                        .param("searchString", "test")
                        .param("newTag", "Tag 1")
                        .principal(authentication))
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:./search?searchString=test"));

        mockMvc.perform(get("/search")
                .param("searchString", "test")
                .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(view().name("searchResultsTemplate"))
                .andExpect(model().attribute("searchString", "test"))
                .andExpect(model().attribute("searchTags", List.of("Tag 1")));
    }
}
