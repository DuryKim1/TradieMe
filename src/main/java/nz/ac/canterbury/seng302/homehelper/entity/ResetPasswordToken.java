package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

@Entity
public class ResetPasswordToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String userEmail;

    @Column(nullable = false)
    private String token;

    /**
     * JPA required no-args constructor
     */
    protected ResetPasswordToken() {}

    public ResetPasswordToken(String userEmail, String token) {
        this.userEmail = userEmail;
        this.token = token;
    }

    public Long getId() {
        return id;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public String getToken() {
        return token;
    }
}
