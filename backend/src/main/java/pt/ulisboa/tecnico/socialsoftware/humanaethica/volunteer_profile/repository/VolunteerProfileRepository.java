package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteer_profile.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteer_profile.domain.VolunteerProfile;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity;

import java.util.List;

@Repository
@Transactional
public interface VolunteerProfileRepository extends JpaRepository<VolunteerProfile, Integer> {
    @Query("SELECT p FROM volunteer_profile p WHERE p.volunteer.id = :volunteerId")
    List<Activity> getVolunteerProfileById(Integer volunteerId);

}