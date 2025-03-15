package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Task;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Task repository accessor using Spring's @link{CrudRepository}.
 */
@Repository
public interface TaskRepository extends CrudRepository<Task, Long> {
    List<Task> findAll();
}
