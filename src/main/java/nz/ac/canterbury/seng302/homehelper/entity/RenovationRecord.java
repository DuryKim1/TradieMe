package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.util.List;

/**
 * Entity class reflecting a renovation record
 */
@Entity
public class RenovationRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "renovation_record_id")
    private Long id;

    @Column(nullable = false, length = 60)
    private String name;

    @Column(nullable = false)
    private String userEmail;

    @Column(nullable = false, length = 512)
    private String description;

    @ElementCollection
    private List<String> rooms;

    @Column()
    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "renovation_record_id")
    private List<Task> tasks;

    /**
     * JPA required no-args constructor
     */
    public RenovationRecord() {}

    /**
     * Creates a new RenovationRecord object
     * @param name name of the renovation record
     * @param description description of the renovation in the record
     */
    public RenovationRecord(String name, String description, List<String> rooms) {
        this.name = name;
        this.description = description;
        this.rooms = rooms;
    }

    public RenovationRecord(String name, String description, List<String> rooms, String userEmail) {
        this.name = name;
        this.description = description;
        this.rooms = rooms;
        this.userEmail = userEmail;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {this.id = id;}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getRooms() {
        return rooms;
    }

    public void setRooms(List<String> rooms) {
        this.rooms = rooms;
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public void setTasks(List<Task> tasks) {this.tasks = tasks;}

    public String getUserEmail() {
        return this.userEmail;
    }

    public Boolean authenticatePage(String name, long id, String userEmail) {
        return this.name.equals(name) && this.userEmail.equals(userEmail) && this.id == id;
    }
}
