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

    @Column(nullable = false)
    private String streetAddress;

    @Column()
    private String suburb;

    @Column()
    private String city;

    @Column()
    private String postcode;

    @Column()
    private String country;

    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "renovation_record_id")
    private List<Room> rooms;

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
    public RenovationRecord(String name, String description) {
        this.name = name;
        this.description = description;
        this.rooms = new ArrayList<>();
        this.tasks = new ArrayList<>();
    }

    public RenovationRecord(String name, String description, List<String> locationInfo, List<Room> rooms, String userEmail) {
        this.name = name;
        this.description = description;
        if (!locationInfo.isEmpty()) {
            if (locationInfo.size() > 0) {
                this.streetAddress = locationInfo.get(0);
            }
            if (locationInfo.size() > 1) {
                this.suburb = locationInfo.get(1);
            }
            if (locationInfo.size() > 2) {
                this.city = locationInfo.get(2);
            }
            if (locationInfo.size() > 3) {
                this.postcode = locationInfo.get(3);
            }
            if (locationInfo.size() > 4) {
                this.country = locationInfo.get(4);
            }
        }
        this.rooms = rooms;
        this.userEmail = userEmail;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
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

    public void setId(Long id) {this.id = id;}

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setAddress(String streetAddress) {
        this.streetAddress = streetAddress;
    }
    public String getAddress() {
        return streetAddress;
    }
    public void setSuburb(String suburb) {
        this.suburb = suburb;
    }
    public String getSuburb() {
        return suburb;
    }
    public void setCity(String city) {
        this.city = city;
    }
    public String getCity() {
        return city;
    }
    public void setPostcode(String postcode) {
        this.postcode = postcode;
    }
    public String getPostcode() {
        return postcode;
    }
    public void setCountry(String country) {
        this.country = country;
    }
    public String getCountry() {
        return country;
    }

    public void setRooms(List<Room> rooms) {
        this.rooms = rooms;
    }

    public void setTasks(List<Task> tasks) {this.tasks = tasks;}

    public String getUserEmail() {
        return this.userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public Boolean authenticatePage(String name, long id, String userEmail) {
        return this.name.equals(name) && this.userEmail.equals(userEmail) && this.id == id;
    }
}
