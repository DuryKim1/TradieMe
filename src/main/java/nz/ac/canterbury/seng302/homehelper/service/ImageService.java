package nz.ac.canterbury.seng302.homehelper.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
public class ImageService {

    ValidationService validationService;

    @Autowired
    public ImageService(ValidationService validationService) {
        this.validationService = validationService;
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
}
