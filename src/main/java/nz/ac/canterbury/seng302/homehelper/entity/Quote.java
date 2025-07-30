package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

@Entity
public class Quote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "renovation_record_id")
    private Long id;

    @Column(nullable = false)
    private float price;

    @Column(nullable = false)
    private String executionTime;

    @Column
    private String email;

    @Column
    private String phoneNumber;

    @Column
    private String description;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "job_id")
    private Job job;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User user;

    public Quote() {}


}
