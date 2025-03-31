package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Task repository accessor using Spring's @link{CrudRepository}.
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findAll();

    @Query("SELECT COUNT(t.id) from Task t WHERE t.renovationRecord = :renovationRecordId")
    long countTasksForRenovation(RenovationRecord renovationRecordId);

    @Query("SELECT t FROM Task t WHERE t.renovationRecord = :renovationRecord")
    Slice<Task> findAllFromRenovationRecord(RenovationRecord renovationRecord, Pageable pageable);
}
