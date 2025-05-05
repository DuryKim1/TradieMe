package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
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

    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "renovation_record_id")
    private List<Room> rooms;

    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "renovation_record_id")
    private List<Task> tasks;

    @Column(nullable = false)
    private boolean isPublic = false;

    /**
     * JPA required no-args constructor
     */
    public RenovationRecord() {}

    /**
     * Creates a new RenovationRecord object
     * @param name name of the renovation record
     * @param description description of the renovation in the record
     */
    public RenovationRecord(String name, String description) {
        this.name = name;
        this.description = description;
        this.rooms = new ArrayList<>();
        this.tasks = new ArrayList<>();
    }

    public RenovationRecord(String name, String description, List<Room> rooms, String userEmail) {
        this.name = name;
        this.description = description;
        this.rooms = rooms;
        this.userEmail = userEmail;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getUserEmail() {
        return this.userEmail;
    }

    public String getDescription() {
        return description;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public boolean getIsPublic() {
        return isPublic;
    }

    public void setId(Long id) {this.id = id;}

    public void setName(String name) {
        this.name = name;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setRooms(List<Room> rooms) {
        this.rooms = rooms;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }

    public void setIsPublic(boolean isPublic) {
        this.isPublic = isPublic;
    }

    public Boolean authenticatePage(String name, long id, String userEmail) {
        return this.name.equals(name) && this.userEmail.equals(userEmail) && this.id == id;
    }
}
