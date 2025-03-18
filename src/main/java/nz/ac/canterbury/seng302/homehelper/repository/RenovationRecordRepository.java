package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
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

    @Modifying
    @Query("UPDATE RenovationRecord r SET r.name = :name WHERE r.id = :id")
    void updateName(@Param("id") Long id, @Param("name") String name);
}
