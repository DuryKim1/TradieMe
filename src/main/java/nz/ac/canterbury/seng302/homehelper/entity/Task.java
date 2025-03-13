package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.util.Calendar;
import java.util.List;

@Entity
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "task_id")
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column
    private String dueDate;

    @Column()
    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "task_id")
    private List<Room> rooms;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "renovation_record_id")
    private RenovationRecord renovationRecord;

    public Task() {}

    public Task(String name, String description, String dueDate) {
        this.name = name;
        this.description = description;
        this.dueDate = dueDate;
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

    public void setRenovationRecord(RenovationRecord renovationRecord) {this.renovationRecord = renovationRecord;}
}
