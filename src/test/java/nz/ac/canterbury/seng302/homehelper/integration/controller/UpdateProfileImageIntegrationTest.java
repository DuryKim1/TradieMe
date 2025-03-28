package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.account.EditProfileController;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.repository.UserRepository;
import nz.ac.canterbury.seng302.homehelper.service.ImageService;
import nz.ac.canterbury.seng302.homehelper.service.UserService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
public class UpdateProfileImageIntegrationTest {

    @Autowired
    private EditProfileController editProfileController;

    private MockMvc mockMvc;

    @Autowired
    private ImageService imageService;

    @Autowired
    private UserService userService;

    @MockBean
    private UserRepository userRepository;

    @PostConstruct
    public void setup() {mockMvc = MockMvcBuilders.standaloneSetup(editProfileController).build(); }


    @Test
    void addProfileImage_InvalidImageType_ReturnsError() throws Exception {
        when(userRepository.findUserById((long) 1)).thenReturn(new User("F", "O", "fo@gmail.com", "p123", null));

        MockMultipartFile file = new MockMultipartFile("submittedFile", "test.gif", "image/gif", "test".getBytes());

        mockMvc.perform(multipart("/updateImage")
                    .file(file)
                    .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("errorMessage", "Image must be of type png, jpg or svg"));

    }
}
