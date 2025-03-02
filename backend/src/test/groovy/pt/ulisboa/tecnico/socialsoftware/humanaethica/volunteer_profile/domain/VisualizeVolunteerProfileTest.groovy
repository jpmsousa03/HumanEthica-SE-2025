@DataJpaTest
class VisualizeVolunteerProfileTest extends SpockTest {

    Volunteer volunteer = Mock()
    User user = Mock()
    
    def "Visualize a volunteer profile as an User"() {
        when:
        volunteer.createVolunteerProfile(SHORT_BIO, volunteer)
        def profile = user.visualizeVolunteerProfile(volunteer)

        then:
        profile == volunteer.getProfile()
        profile.getVolunteer() == volunteer

    }
}