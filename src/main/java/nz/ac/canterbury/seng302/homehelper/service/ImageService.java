package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

@Service
public class ImageService {

    UserService userService;
    ValidationService validationService;

    @Autowired
    public ImageService(ValidationService validationService, UserService userService) {
        this.validationService = validationService;
        this.userService = userService;
    }

    /**
     * Validates a image submitted by a user and returns a unique error message for each type of error
     * @param file a file submitted by the user
     */
    public void validateImage(MultipartFile file) {
        if (!validationService.checkImageType(file)) {
            throw new IllegalArgumentException("Image must be of type png, jpg or svg");
        }
        if (!validationService.checkImageSize(file)) {
            throw new IllegalArgumentException("Image must be less than 10MB");
        }
    }

    public void saveImage(MultipartFile file, User user) throws IOException {
        String uniqueFileName = "user" + user.getId().toString() + file.getOriginalFilename();

        Path currentDir = Paths.get("").toAbsolutePath();
        Path uploadPath = currentDir.resolve("src/main/resources/static/images");

        Path filePath = uploadPath.resolve(uniqueFileName);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        userService.updateProfile(user.getId(), user.getEmail(), user.getFirstName(), user.getLastName(), uniqueFileName);
    }
}
