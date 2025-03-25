package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.ResetPasswordToken;
import nz.ac.canterbury.seng302.homehelper.repository.ResetPasswordTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ScheduledExecutorService;


/**
 * Service class for ResetPasswordTokens.
 * This class links automatically with @link{ResetPasswordTokenRepository}
 */
@Service
public class ResetPasswordService {
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private final ResetPasswordTokenRepository resetPasswordTokenRepository;
    private final SecureRandom secureRandom;

    @Autowired
    public ResetPasswordService(ResetPasswordTokenRepository resetPasswordTokenRepository) {
        this.resetPasswordTokenRepository = resetPasswordTokenRepository;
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

    public void addResetPasswordToken(ResetPasswordToken resetPasswordToken) {
        resetPasswordTokenRepository.save(resetPasswordToken);
        new TenMinDatabaseCleaner<>(this::removeResetPasswordToken, resetPasswordToken);

//        new Thread(() -> { // maybe replace with a ScheduledExecutorService
//            try {
//                Thread.sleep(TEN_MINUTES);
//            } catch (InterruptedException e) {
//                throw new RuntimeException(e);
//            }
//            removeResetPasswordToken(resetPasswordToken);
//        }).start();
    }

    public Void removeResetPasswordToken(ResetPasswordToken resetPasswordToken) {
        resetPasswordTokenRepository.delete(resetPasswordToken);
        return null;
    }

    public ResetPasswordToken getByToken(String token) {
        return resetPasswordTokenRepository.findByToken(token).orElse(null);
    }
}
