package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Service class for RenovationRecords.
 * This class links automatically with @link{RenovationRecordRepository}
 */
@Service
public class RenovationRecordService {
    private final RenovationRecordRepository renovationRecordRepository;

    @Autowired
    public RenovationRecordService(RenovationRecordRepository renovationRecordRepository) {
        this.renovationRecordRepository = renovationRecordRepository;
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

    public void editRenovationRecord(RenovationRecord renovationRecord, String name, String description, List<String> rooms) {
        validateRenovationRecord(renovationRecord, name, description, rooms, true);
        renovationRecord.setName(name);
        renovationRecord.setDescription(description);
        renovationRecord.setRooms(rooms);
        renovationRecordRepository.save(renovationRecord);
    }

    public void validateRenovationRecord(RenovationRecord record, String name, String description, List<String> rooms, boolean editMode) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Renovation record name cannot by empty");
        } else if (name.length() > 60) {
            throw new IllegalArgumentException("Renovation record name must be 60 characters or less");
        }
        if (containsNonAlphaNumeric(name)) {
            throw new IllegalArgumentException("Renovation record name must only include letters, numbers, spaces, dots, commas, hyphens or apostrophes");
        }
        if (editMode) {
            if (!Objects.equals(record.getName(), name) && !checkIsUnique(name)) {
                throw new IllegalArgumentException("Record name is not unique");
            }
        } else if (renovationRecordRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Record name is not unique");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Please provide a valid description");
        } else if (description.length() > 512) {
            throw new IllegalArgumentException("Renovation record description must be 512 characters or less");
        }
        for (String room : rooms) {
            if (containsNonAlphaNumeric(room)) {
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
     * Checks if the name of a record includes any characters it's not supposed to have
     * @param name String of the name of a renovation record
     */
    public boolean containsNonAlphaNumeric(String name) {
        Pattern p = Pattern.compile("[^\\p{L}\\p{N} .,'-]"); //ChatGPT used to find how to make regular expression
        return p.matcher(name).find();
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
