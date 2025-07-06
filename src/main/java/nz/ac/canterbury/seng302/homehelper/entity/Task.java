package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Entity class reflecting a task of a renovation record
 */
@Entity
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "task_id")
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 1024) // Was 512, but needed to be larger to allow emojis
    private String description;

    @Column
    private String dueDate;

    @ManyToMany(mappedBy = "tasks", fetch = FetchType.EAGER)
    private List<Room> rooms;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "renovation_record_id")
    private RenovationRecord renovationRecord;

    @Column
    private String icon = null;

    /**
     * JPA required no-args constructor
     */
    public Task() {}

    /**
     * Creates a new Task object
     * @param name name of the task
     * @param description description of the task
     * @param dueDate date when the task should be done
     */
    public Task(String name, String description, String dueDate) {
        this.name = name;
        this.description = description;
        this.dueDate = dueDate;
        this.rooms = new ArrayList<>();
    }

    public Long getId() {return id;}

    public String getName() {return name;}

    public String getDescription() {return description;}

    public String getDueDate() {return dueDate;}

    public List<Room> getRooms() {return rooms;}

    public RenovationRecord getRenovationRecord() {return renovationRecord;}

    public void setId(Long id) {this.id = id;}

    public void setName(String name) {this.name = name;}

    public void setDescription(String description) {this.description = description;}

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public void setRooms(List<Room> rooms) {this.rooms = rooms;}

    public void addRoom(Room room) {this.rooms.add(room);}

    public void removeRoom(Room room) {this.rooms.remove(room);}

    public void setRenovationRecord(RenovationRecord renovationRecord) {this.renovationRecord = renovationRecord;}

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }
}
