//package nz.ac.canterbury.seng302.homehelper.unit.service;
//
//import nz.ac.canterbury.seng302.homehelper.service.ImageService;
//import nz.ac.canterbury.seng302.homehelper.service.UserService;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.mock.web.MockMultipartFile;
//
//import static org.junit.jupiter.api.Assertions.assertThrows;
//
//@SpringBootTest
//public class ImageServiceTests {
//
//    @Autowired
//    UserService userService;
//    @Autowired
//    private ImageService imageService;
//
//    @Test
//    void imageValidation_InValidType_ThrowsException() {
//        MockMultipartFile file = new MockMultipartFile("file", "test.gif", "image/gif", "test".getBytes());
//        assertThrows(IllegalArgumentException.class, () -> {
//            imageService.validateImage(file);
//        }, "Image must be of type png, jpg or svg");
//    }
//}
