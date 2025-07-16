package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity class reflecting a job of a renovation record
 */
@Entity
public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "job_id")
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 1024) // Was 512, but needed to be larger to allow emojis
    private String description;

    @Column
    private String dueDate;

    @ManyToMany(mappedBy = "jobs", fetch = FetchType.EAGER)
    private List<Room> rooms;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "renovation_record_id")
    private RenovationRecord renovationRecord;

    @Column
    private String icon = null;

    @Column
    private String status;

    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "job_id")
    private List<Expense> expenses;

    /**
     * JPA required no-args constructor
     */
    public Job() {}

    /**
     * Creates a new Job object
     * @param name name of the job
     * @param description description of the job
     * @param dueDate date when the job should be done
     */
    public Job(String name, String description, String dueDate) {
        this.name = name;
        this.description = description;
        this.dueDate = dueDate;
        this.rooms = new ArrayList<>();
        this.status = "Not Started";
        this.expenses = new ArrayList<>();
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

    public String getStatus() { return status; }

    public String getColor() {
        return switch (status) {
            case "Not Started" -> "white";
            case "In Progress" -> "blue";
            case "Completed" -> "green";
            case "Cancelled" -> "red";
            case "Blocked" -> "black";
            default -> throw new IllegalStateException("Unexpected value: " + status);
        };
    }

    public List<Expense> getExpenses() {return expenses;}

    public void setExpenses(List<Expense> expenses) {this.expenses = expenses;}

    public void addExpense(Expense expense) {this.expenses.add(expense);}

    public void removeExpense(Expense expense) {this.expenses.remove(expense);}
}
