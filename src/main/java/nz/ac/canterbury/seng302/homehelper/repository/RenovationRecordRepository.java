package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Renovation record repository accessor using Spring's @link{CrudRepository}.
 */
@Repository
public interface RenovationRecordRepository extends CrudRepository<RenovationRecord, Long> {
    List<RenovationRecord> findAll();
    void deleteById(Long id);
    Optional<RenovationRecord> findByName(String name);
}
