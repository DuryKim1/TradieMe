package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.RecentRenovation;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecentRenovationRepository extends CrudRepository<RecentRenovation, Long> {
    List<RecentRenovation> findAll();
}
