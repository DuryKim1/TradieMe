package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Quote;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for quotes
 */
@Repository
public interface QuoteRepository extends JpaRepository<Quote, Long> {
    List<Quote> findAllByDescription(String description);
    List<Quote> findAllByUserId(Long userId);
    List<Quote> findAllByJobId(Long jobId);
    List<Quote> findAllByUser(User user);
    /**
     * Gets the quotes sent by a user, filtered with a given status. If status is null then the
     * filter is ignored.
     * @param userEmail the email of the user that sent the quotes.
     * @param status the status used to filter the quotes
     * @return a list of quotes sent by a user filtered with a given status.
     */
    @Query("SELECT q FROM Quote q WHERE q.user.email = :userEmail AND (:status is NULL OR LOWER(q.status) = :status)")
    List<Quote> findSentQuotes(String userEmail, String status);
    /**
     * Gets the received quotes of jobs owned by a given user. The quotes are filtered to a
     * status. If the status is null then the filter is ignored.
     * @param userEmail the email of the owner of the jobs for which quotes have been sent to.
     * @param status the status used to filter the quotes.
     * @return a list of quotes received by a user filtered with a given status.
     */
    @Query("SELECT q FROM Quote q WHERE q.job.renovationRecord.userEmail = :userEmail AND (:status is NULL OR LOWER(q.status) = :status)")
    List<Quote> findReceivedQuotes(String userEmail, String status);
    /**
     * Gets the quotes sent by a user, filtered with a given status. If status is null then the
     * filter is ignored.
     * @param userEmail the email of the user that sent the quotes.
     * @param status the status used to filter the quotes
     * @param pageable informs the repo to return a slice of quotes for pages
     * @return a list of quotes sent by a user filtered with a given status.
     */
    @Query("SELECT q FROM Quote q WHERE q.user.email = :userEmail AND (:status is NULL OR LOWER(q.status) = :status)")
    Slice<Quote> findSentQuotesPaged(String userEmail, String status, Pageable pageable);
    /**
     * Gets the received quotes of jobs owned by a given user. The quotes are filtered to a
     * status. If the status is null then the filter is ignored.
     * @param userEmail the email of the owner of the jobs for which quotes have been sent to.
     * @param status the status used to filter the quotes.
     * @param pageable informs the repo to return a slice of quotes for pages
     * @return a list of quotes received by a user filtered with a given status.
     */
    @Query("SELECT q FROM Quote q WHERE q.job.renovationRecord.userEmail = :userEmail AND (:status is NULL OR LOWER(q.status) = :status)")
    Slice<Quote> findReceivedQuotesPaged(String userEmail, String status, Pageable pageable);
    void deleteAll();
}
