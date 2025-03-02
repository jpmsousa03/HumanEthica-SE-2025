@Repository
@Transactional
public interface VolunteerProfileRepository extends JpaRepository<VolunteerProfile, Integer> {
    @Query("SELECT p FROM volunteer_profile p WHERE p.volunteer.id = :volunteerId")
    List<Activity> getVolunteerProfileById(Integer volunteerId);

}