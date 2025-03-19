package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Service class for RenovationRecords.
 * This class links automatically with @link{RenovationRecordRepository}
 */
@Service
public class RenovationRecordService {
    private final RenovationRecordRepository renovationRecordRepository;
    private final RoomRepository roomRepository;
    private final ValidationService validationService;

    @Autowired
    public RenovationRecordService(RenovationRecordRepository renovationRecordRepository, RoomRepository roomRepository) {
        this.renovationRecordRepository = renovationRecordRepository;
        this.roomRepository = roomRepository;
        this.validationService = new ValidationService();
    }

    /**
     * Gets all renovation records in database storage
     * @return All renovation records currently saved in storage
     */
    public List<RenovationRecord> getRenovationRecords() {
        return renovationRecordRepository.findAll();
    }

    /**
     * Validates attribute values of a renovation record.
     * If all values are correct, then record is added to storage.
     * Otherwise, throws an exception and displays all failed validations
     * @param renovationRecord Renovation record being validated and saved
     */
    public void addRenovationRecord(RenovationRecord renovationRecord) {
        validateRenovationRecord(renovationRecord, renovationRecord.getName(), renovationRecord.getDescription(), renovationRecord.getRooms(), false);
        renovationRecordRepository.save(renovationRecord);
    }

    public void editRenovationRecord(RenovationRecord renovationRecord, String name, String description, List<Room> rooms) {
        validateRenovationRecord(renovationRecord, name, description, rooms, true);

        if (!renovationRecord.getName().equals(name)) {
            renovationRecord.setName(name);
            renovationRecordRepository.save(renovationRecord);
        }

        if (!renovationRecord.getDescription().equals(description)) {
            renovationRecord.setDescription(description);
            renovationRecordRepository.save(renovationRecord);
        }

        List<Room> roomsToDelete = new ArrayList<>();
        for (Room room : renovationRecord.getRooms()) {
            if (!rooms.stream().map(Room::getName).toList().contains(room.getName())) {
                roomsToDelete.add(room);
            }
        }
        for (Room room : roomsToDelete) {
            renovationRecord.getRooms().remove(room);
            roomRepository.deleteById(room.getId());
        }
        for (Room room : rooms) {
            if (!renovationRecord.getRooms().stream().map(Room::getName).toList().contains(room.getName())) {
                room.setRenovationRecord(renovationRecord);
                roomRepository.save(room);
            }
        }
    }

    public void validateRenovationRecord(RenovationRecord record, String name, String description, List<Room> rooms, boolean editMode) {
        if (validationService.checkStringEmpty(name)) {
            throw new IllegalArgumentException("Renovation record name cannot by empty");
        }
        if (validationService.containsNonAlphaNumeric(name)) {
            throw new IllegalArgumentException("Renovation record name must only include letters, numbers, spaces, dots, commas, hyphens or apostrophes");
        }
        if (editMode) {
            if (!Objects.equals(record.getName(), name) && !checkIsUnique(name)) {
                throw new IllegalArgumentException("Record name is not unique");
            }
        } else if (renovationRecordRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Record name is not unique");
        }
        if (validationService.checkStringEmpty(description)) {
            throw new IllegalArgumentException("Please provide a valid description");
        } else if (!validationService.checkDescriptionLength(description)) {
            throw new IllegalArgumentException("Renovation record description must be 512 characters or less");
        }
        for (Room room : rooms) {
            if (validationService.containsNonAlphaNumeric(room.getName())) {
                throw new IllegalArgumentException("Renovation record room names must only include letters, numbers, spaces, dots, commas, hyphens or apostrophes");

            }
        }
    }

    /**
     * Deletes a renovation record from database storage
     * @param recordId ID of the record wanting to be deleted
     */
    public void deleteRenovationRecord(Long recordId) {
        renovationRecordRepository.deleteById(recordId);
    }


    /**
     * Checks if the name of a record is unique from other record names
     * @param name Name of the renovation record
     * @return Boolean showing if the record name is unique
     */
    public boolean checkIsUnique(String name) {
        List<RenovationRecord> records = getRenovationRecords();
        for (RenovationRecord record: records)  {
            if (Objects.equals(record.getName(), name)) {
                return false;
            }
        }
        return true;
    }
}
