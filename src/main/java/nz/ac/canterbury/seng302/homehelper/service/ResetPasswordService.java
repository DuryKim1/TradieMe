package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.ResetPasswordToken;
import nz.ac.canterbury.seng302.homehelper.repository.ResetPasswordTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;


/**
 * Service class for ResetPasswordTokens.
 * This class links automatically with @link{ResetPasswordTokenRepository}
 */
@Service
public class ResetPasswordService {
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final long TEN_MINUTES = 600000; // in milliseconds

    private final ResetPasswordTokenRepository resetPasswordTokenRepository;
    private final TaskScheduler taskScheduler;
    private final SecureRandom secureRandom;

    /**
     * Constructor for the resetPasswordService.
     * @param resetPasswordTokenRepository repo for the {@link ResetPasswordToken} entity.
     * @param taskScheduler spring boot task scheduler.
     */
    @Autowired
    public ResetPasswordService(ResetPasswordTokenRepository resetPasswordTokenRepository, TaskScheduler taskScheduler) {
        this.resetPasswordTokenRepository = resetPasswordTokenRepository;
        this.taskScheduler = taskScheduler;
        this.secureRandom = new SecureRandom();
    }

    /**
     * MADE BY CHATGPT. Takes the randomSecure and generates a random unique secure token
     * @return a 10 character long secure random unique code.
     */
    public String generateRandomCode() {
        int length = 10; // 10 random characters for the code
        StringBuilder code = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = secureRandom.nextInt(CHARACTERS.length());
            code.append(CHARACTERS.charAt(index));
        }
        return code.toString();
    }

    /**
     * Adds a resetPasswordToken to the repo and schedules a task to delete the token
     * from the repo ten minutes later.
     * @param resetPasswordToken the token being added to the repo
     */
    public void addResetPasswordToken(ResetPasswordToken resetPasswordToken) {
        resetPasswordTokenRepository.save(resetPasswordToken);
        taskScheduler.schedule(()->removeResetPasswordToken(resetPasswordToken), Instant.now().plusMillis(TEN_MINUTES));
    }

    /**
     * Simply deletes a resetPasswordToken from the repo.
     * @param resetPasswordToken the token being deleted.
     */
    public void removeResetPasswordToken(ResetPasswordToken resetPasswordToken) {
        resetPasswordTokenRepository.delete(resetPasswordToken);
    }

    /**
     * Searches the repo for a resetPasswordToken with the given token.
     * @param token a 10 character string which is the token.
     * @return The resetPasswordToken if found
     */
    public ResetPasswordToken getByToken(String token) {
        return resetPasswordTokenRepository.findByToken(token).orElse(null);
    }
}
