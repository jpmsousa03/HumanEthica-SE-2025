import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer;

@DataJpaTest
class CreateVolunteerProfileTest extends SpockTest {

    Participation participation = Mock()
    Volunteer volunteer = Mock()

    def void setUp() {
        
    }

    def "Create volunteer profile: "() {
        when:
        volunteer.createVolunteerProfile(SHORT_BIO, volunteer)
        def result = volunteer.getProfile()

        then:
        result.getShortBio() == SHORT_BIO
        result.getVolunteer() == volunteer
    }

    @Unroll
    def "Create volunteer profile and violate short bio lenght invariance"() {
        when:
        new VolunteerProfile(shortBio, volunteer)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == errorMessage

        where:
        shortBio          || errorMessage
        "short"           || ErrorMessage.SHORT_BIO_SHOULD_BE_AT_LEAST_TEN_CHARACTERS_LONG
        "123456789"       || ErrorMessage.SHORT_BIO_SHOULD_BE_AT_LEAST_TEN_CHARACTERS_LONG
        "valid bio text"  || null

    }
}