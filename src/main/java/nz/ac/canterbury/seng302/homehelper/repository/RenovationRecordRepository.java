package nz.ac.canterbury.seng302.homehelper.repository;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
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

    @Query("SELECT record FROM RenovationRecord record WHERE record.userEmail = :email")
    List<RenovationRecord> findRenovationRecordsByEmail(@Param("email") String email);


    @Transactional
    @Query(value = "SELECT r FROM RenovationRecord r " +
            "WHERE (r.isPublic = TRUE OR r.userEmail = :currentUser) " +
//            "WHERE (r.userEmail = :currentUser) " +
            "AND (upper(r.name) LIKE upper(concat('%', :searchString, '%')) " +
            "OR upper(r.description) LIKE upper(concat('%', :searchString, '%')) )")
    List<RenovationRecord> findMatchingRenovationRecordsBySearchString(@Param("searchString") String searchString, @Param("currentUser") String currentUser);

    @Transactional
    @Query(value = "SELECT DISTINCT * FROM RENOVATION_RECORD " +
            "WHERE (RENOVATION_RECORD.IS_PUBLIC = TRUE OR RENOVATION_RECORD.USER_EMAIL = :currentUser) " +
            "AND ((upper(RENOVATION_RECORD.NAME) LIKE upper(concat('%', :searchString, '%')) " +
            "OR upper(RENOVATION_RECORD.DESCRIPTION) LIKE upper(concat('%', :searchString, '%')) )" +
            "AND RENOVATION_RECORD.RENOVATION_RECORD_ID IN (SELECT RENOVATION_RECORD_ID " +
            "FROM RENOVATION_RECORD_TAG join TAG on RENOVATION_RECORD_TAG.TAG_ID = TAG.TAG_ID " +
            "Where TAG.NAME in :searchTags " +
            "group by RENOVATION_RECORD_ID " +
            "having count(renovation_record_id) = :#{#searchTags.size()} ))", nativeQuery = true)
    List<RenovationRecord> findMatchingRecordsByStringAndTags(@Param("searchString") String searchString, @Param("currentUser") String currentUser, @Param("searchTags") List<String> searchTags);

    @Transactional
    @Query(value = "SELECT DISTINCT * FROM RENOVATION_RECORD " +
            "WHERE (RENOVATION_RECORD.IS_PUBLIC = TRUE OR RENOVATION_RECORD.USER_EMAIL = :currentUser) " +
            "AND ((upper(RENOVATION_RECORD.NAME) LIKE null " +
            "OR upper(RENOVATION_RECORD.DESCRIPTION) LIKE null) " +
            "OR RENOVATION_RECORD.RENOVATION_RECORD_ID IN (SELECT RENOVATION_RECORD_ID " +
            "FROM RENOVATION_RECORD_TAG join TAG on RENOVATION_RECORD_TAG.TAG_ID = TAG.TAG_ID " +
            "Where TAG.NAME in :searchTags " +
            "group by RENOVATION_RECORD_ID " +
            "having count(renovation_record_id) = :#{#searchTags.size()} ))", nativeQuery = true)
    List<RenovationRecord> findMatchingRecordsByEmptyStringAndTags(@Param("currentUser") String currentUser, @Param("searchTags") List<String> searchTags);
}