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

    /**
     * Saves the image the user uploaded to server side storage and saves the name of the file to the users profile
     * @param file Img file which the user has uploaded
     * @param user The logged-in user who is changing their profile picture
     * @throws IOException Error which can be thrown due to creating new directory
     */
    public void saveImage(MultipartFile file, User user) throws IOException {
        String uniqueFileName = "user" + user.getId().toString() + file.getOriginalFilename();

        Path uploadPath = Paths.get("uploads/images");

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        Path filePath = uploadPath.resolve(uniqueFileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Saving image at: " + filePath.toAbsolutePath());
        List<String> locationInfo = List.of(user.getStreetAddress(), user.getSuburb(), user.getCity(), user.getPostcode(), user.getCountry());
        userService.updateProfile(user.getId(), user.getEmail(), user.getFirstName(), user.getLastName(),
                locationInfo, uniqueFileName);
    }
}
