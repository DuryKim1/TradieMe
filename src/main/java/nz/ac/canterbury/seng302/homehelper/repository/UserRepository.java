package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.FormResult;
import nz.ac.canterbury.seng302.homehelper.entity.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends CrudRepository<User, Long> {

    List<User> findAll();

    @Query("SELECT u.password FROM User u WHERE LOWER(u.email) = LOWER(:email)")
    String findPasswordByEmailIgnoreCase(@Param("email")String email);

    @Query("SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:email)")
    User findByEmailContainingIgnoreCase(@Param("email") String email);

    @Query("SELECT u.verificationCode FROM User u WHERE u.verificationCode = :verificationCode")
    String findVerificationCodeByVerificationCode(@Param("verificationCode") String verificationCode);


}
