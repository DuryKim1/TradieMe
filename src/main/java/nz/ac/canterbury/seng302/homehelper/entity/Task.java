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
    private Calendar dueDate;

    @ElementCollection
    private List<String> rooms;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "renovation_record_id")
    private RenovationRecord renovationRecord;

    public Task() {}

    public Task(String name, String description, String dueDate, List<String> rooms) {}

    public Long getId() {return id;}

    public String getName() {return name;}

    public String getDescription() {return description;}

    public Calendar getDueDate() {return dueDate;}

    public List<String> getRooms() {return rooms;}

    public void setId(Long id) {this.id = id;}

    public void setName(String name) {this.name = name;}

    public void setDescription(String description) {this.description = description;}

    public void setDueDate(Calendar dueDate) {
        this.dueDate = dueDate;
    }

    public void setRooms(List<String> rooms) {this.rooms = rooms;}
}
