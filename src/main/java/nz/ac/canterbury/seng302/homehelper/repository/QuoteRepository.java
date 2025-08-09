package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Quote;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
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
    void deleteAll();
}
