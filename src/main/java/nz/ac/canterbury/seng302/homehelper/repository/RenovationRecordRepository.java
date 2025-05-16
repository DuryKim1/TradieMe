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
    @Query(value = "SELECT DISTINCT * FROM RENOVATION_RECORD " +
            "WHERE (RENOVATION_RECORD.IS_PUBLIC = TRUE OR RENOVATION_RECORD.USER_EMAIL = :currentUser) " +
//            "AND (upper(RENOVATION_RECORD.NAME) LIKE upper(concat('%', :searchString, '%')) " +
            "AND (upper(RENOVATION_RECORD.NAME) LIKE null " +
//            "OR upper(RENOVATION_RECORD.DESCRIPTION) LIKE upper(concat('%', :searchString, '%')) )" +
            "OR upper(RENOVATION_RECORD.DESCRIPTION) LIKE null )" +
            "OR RENOVATION_RECORD.RENOVATION_RECORD_ID IN (SELECT RENOVATION_RECORD_ID " +
                        "FROM RENOVATION_RECORD_TAG join TAG on RENOVATION_RECORD_TAG.TAG_ID = TAG.TAG_ID " +
                        "Where TAG.NAME in :searchTags)", nativeQuery = true)
//    List<RenovationRecord> findMatchingRecordsByStringAndTags( @Param("searchString") String searchString, @Param("currentUser") String currentUser, @Param("searchTags") List<String> searchTags);
    List<RenovationRecord> findMatchingRecordsByStringAndTags( @Param("currentUser") String currentUser, @Param("searchTags") List<String> searchTags);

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

// select distinct * from renovation_record where renovation_record.renovation_record_id in (select renovation_record_id from renovation_record_tag join tag on renovation_record_tag.tag_id = tag.tag_id where tag.name in ('heating', 'plumbing'))