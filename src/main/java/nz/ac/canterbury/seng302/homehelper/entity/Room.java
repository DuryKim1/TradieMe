package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "room_id")
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "renovation_record_id")
    private RenovationRecord renovationRecord;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "room_task",
            joinColumns = @JoinColumn(name = "room_id"),
            inverseJoinColumns = @JoinColumn(name = "task_id")
    )
    private List<Task> tasks;

    public Room() {}

    public Room(String name) {
        this.name = name;
        this.tasks = new ArrayList<>();
    }

    public Long getId() {
        return id;
    }

    public String getName() {return name;}

    public RenovationRecord getRenovationRecord() {return renovationRecord;}

    public List<Task> getTasks() {return tasks;}

    public void setId(Long id) {this.id = id;}

    public void setName(String name) {this.name = name;}

    public void setRenovationRecord(RenovationRecord renovationRecord) {this.renovationRecord = renovationRecord;}

    public void setTasks(List<Task> tasks) {this.tasks = tasks;}

    public void addTask(Task task) {this.tasks.add(task);}

    public void removeTask(Task task) {this.tasks.remove(task);}
}

