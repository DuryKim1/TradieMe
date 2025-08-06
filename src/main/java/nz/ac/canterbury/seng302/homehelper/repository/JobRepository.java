package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Job;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Job repository accessor using Spring's @link{CrudRepository}.
 */
@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findAll();

    @Query("SELECT COUNT(t.id) from Job t WHERE t.renovationRecord = :renovationRecordId")
    long countJobsForRenovation(RenovationRecord renovationRecordId);

    @Query("SELECT t FROM Job t WHERE t.renovationRecord = :renovationRecord")
    Slice<Job> findAllFromRenovationRecord(RenovationRecord renovationRecord, Pageable pageable);

    @Query("SELECT t FROM Job t WHERE t.renovationRecord = :renovationRecord AND t.status = :filter")
    Slice<Job> findAllFromRenovationRecordFiltered(RenovationRecord renovationRecord, Pageable pageable, String filter);

    @Query("SELECT t FROM Job t WHERE t.isPosted")
    List<Job> findAllPosted();

    @Query("SELECT t FROM Job t WHERE t.isPosted")
    Slice<Job> findAllPostedSlice(Pageable pageable);

    @Query("""
    SELECT t FROM Job t
    WHERE t.isPosted = true
      AND (:keywords IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :keywords, '%')) OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keywords, '%')))
      AND (:city IS NULL OR t.renovationRecord.city = :city)
      AND (:startDate IS NULL OR t.startDate >= :startDate)
      AND (:dueDate IS NULL OR t.dueDate <= :dueDate)
      AND (:jobTypes IS NULL OR t.type = :jobTypes)
    """)
    List<Job> findFilteredJobs(
            @Param("keywords") String keywords,
//            @Param("jobTypes") List<String> jobTypes,
            @Param("jobTypes") String jobTypes,
            @Param("city") String city,
            @Param("startDate") LocalDate startDate,
            @Param("dueDate") LocalDate dueDate
    );

    @Query("""
    SELECT t FROM Job t
    WHERE t.isPosted = true
      AND (:keywords IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :keywords, '%')) OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keywords, '%')))
      AND (:city IS NULL OR t.renovationRecord.city = :city)
      AND (:startDate IS NULL OR t.startDate >= :startDate)
      AND (:dueDate IS NULL OR t.dueDate <= :dueDate)
      AND (:jobTypes IS NULL OR t.type = :jobTypes)
    """)
    Slice<Job> findFilteredJobsSlice(
                @Param("keywords") String keywords,
//                @Param("jobTypes") List<String> jobTypes,
                @Param("jobTypes") String jobTypes,
                @Param("city") String city,
                @Param("startDate") LocalDate startDate,
                @Param("dueDate") LocalDate dueDate,
            Pageable pageable
    );
}
