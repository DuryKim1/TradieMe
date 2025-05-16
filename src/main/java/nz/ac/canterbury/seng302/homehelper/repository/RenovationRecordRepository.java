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
            "AND (upper(r.name) LIKE upper(concat('%', :searchString, '%')) " +
            "OR upper(r.description) LIKE upper(concat('%', :searchString, '%')) )")
    List<RenovationRecord> findMatchingRenovationRecordsBySearchString(@Param("searchString") String searchString, @Param("currentUser") String currentUser);

    @Transactional
    @Query(value = "SELECT DISTINCT r FROM RenovationRecord r " +
            "WHERE (r.isPublic = TRUE OR r.userEmail = :currentUser) " +
            "AND (upper(r.name) LIKE upper(concat('%', :searchString, '%')) " +
            "OR upper(r.description) LIKE upper(concat('%', :searchString, '%')) )" +
            "OR r.id IN (SELECT rr " +
                        "FROM renovation_record_tag rt join Tag t on rt.tag_id == t.tag_id " +
                        "Where t.name in :searchTags)")
    List<RenovationRecord> findMatchingRecordsByStringAndTags(@Param("searchString") String searchString, @Param("searchTags") List<String> searchTags);
}
//SELECT *
//FROM RENOVATION_RECORD
//JOIN RENOVATION_RECORD_TAG ON RENOVATION_RECORD.RENOVATION_RECORD_ID = RENOVATION_RECORD_TAG.RENOVATION_RECORD_ID
//JOIN TAG ON TAG.TAG_ID = RENOVATION_RECORD_TAG.TAG_ID

//SELECT *
//FROM RENOVATION_RECORD, RENOVATION_RECORD_TAG, TAG
//WHERE RENOVATION_RECORD.RENOVATION_RECORD_ID = RENOVATION_RECORD_TAG.RENOVATION_RECORD_ID
//AND RENOVATION_RECORD_TAG.TAG_ID =TAG.TAG_ID

//SELECT DISTINCT *
// FROM RENO_RECORD
//WHERE (r.isPublic = TRUE OR r.userEmail = :currentUser) " +
//        "AND (upper(r.name) LIKE upper(concat('%', :searchString, '%')) " +
//        "OR upper(r.description) LIKE upper(concat('%', :searchString, '%')) )")
// OR RECORD_ID IN (SELECT RECORD_ID FROM RECORD TAG JOIN TAG WHERE TAG IN TAG LIST)