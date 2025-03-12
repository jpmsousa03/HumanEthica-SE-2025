package pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import spock.lang.Unroll
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.VolunteerProfile
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.domain.Participation
import pt.ulisboa.tecnico.socialsoftware.humanaethica.enrollment.domain.Enrollment
import pt.ulisboa.tecnico.socialsoftware.humanaethica.assessment.domain.Assessment
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.dto.VolunteerProfileDto


import spock.lang.*

@DataJpaTest
class CreateVolunteerProfileTest extends SpockTest {

    Volunteer volunteer = Mock()
    Volunteer another_volunteer = Mock()
    Enrollment enrollment = Mock()
    Assessment Assessment = Mock()
    Participation reviewed_participation = Mock()
    Participation another_reviewed_participation = Mock()
    Participation unreviewed_participation = Mock()
    Participation participation_from_other = Mock()

    def volunteerProfileDto

    def setup() {
        given: "volunteer"
        volunteer.getId() >> VOLUNTEER_ID
        volunteer.getParticipations() >> [reviewed_participation, another_reviewed_participation, unreviewed_participation]
        volunteer.getEnrollments() >> [enrollment]
        volunteer.getAssessments() >> [assessment]

        and: "profile info"
        volunteerProfileDto = new VolunteerProfileDto()
        volunteerProfileDto.id = volunteer.getId()
        volunteerProfileDto.shortBio = SHORT_BIO
        volunteerProfileDto.selectedParticipations = [reviewed_participation, another_reviewed_participation]

        and: "reviewed participations from volunteer"
        reviewed_participation.getVolunteer() >> volunteer
        reviewed_participation.getMemberReview() >> MEMBER_REVIEW
        reviewed_participation.getVolunteerRating() >> RATING_1

        another_reviewed_participation.getVolunteer() >> volunteer
        another_reviewed_participation.getMemberReview() >> MEMBER_REVIEW
        another_reviewed_participation.getVolunteerRating() >> RATING_2

        and: "unreviewed participation from volunteer"
        unreviewed_participation.getVolunteer() >> volunteer
        unreviewed_participation.getVolunteerRating() >> null
        unreviewed_participation.getMemberReview() >> null

        and: "reviewed participation from another volunteer"
        participation_from_other.getVolunteer() >> another_volunteer
        participation_from_other.getMemberReview() >> MEMBER_REVIEW
        participation_from_other.getVolunteerRating() >> RATING_3

        another_volunteer.getId() >> VOLUNTEER_ID_2
    }

    def "Create volunteer profile for a volunteer"() {
        when:
        def result = new VolunteerProfile(volunteer, volunteerProfileDto)

        then: "check result"
        result.getVolunteer() == volunteer
        result.getId() == VOLUNTEER_ID
        result.getShortBio() == SHORT_BIO
        result.getParticipations() == volunteer.getParticipations().size()
        result.getEnrollments() == 1
        result.getAssessments() == 1
        result.getAverageRating() == (RATING_1 + RATING_2) / 2
        result.getSelectedParticipations() == [reviewed_participation, another_reviewed_participation]
        and: "invocations"
        1 * volunteer.setProfile(_)
    }

    @Unroll
    def "Create volunteer profile and violate short bio length invariance: "() {
        given:
        volunteerProfileDto.setShortBio(shortBio)

        when:
        new VolunteerProfile(volunteer, volunteerProfileDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == errorMessage

        where:
        shortBio    || errorMessage
        null        || ErrorMessage.SHORT_BIO_SHOULD_BE_AT_LEAST_TEN_CHARACTERS_LONG
        "shortBio"  || ErrorMessage.SHORT_BIO_SHOULD_BE_AT_LEAST_TEN_CHARACTERS_LONG
        "123456789" || ErrorMessage.SHORT_BIO_SHOULD_BE_AT_LEAST_TEN_CHARACTERS_LONG

    }

    def "Create volunteer profile with selected participations from others"() {
        given:
        volunteerProfileDto.selectedParticipations = [reviewed_participation, participation_from_other]

        when:
        new VolunteerProfile(volunteer, volunteerProfileDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.PARTICIPATIONS_NOT_FROM_VOLUNTEER
    }

    def "Create volunteer profile with an unreviewed selected participation in the list"() {
        given:
        volunteerProfileDto.selectedParticipations = [reviewed_participation, unreviewed_participation]

        when:
        new VolunteerProfile(volunteer, volunteerProfileDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.ALL_SELECTED_PARTICIPATIONS_MUST_BE_REVIEWED
    }

    @Unroll
    def "Create volunteer profile with not enough selected participations: "() {
        given:
        volunteerProfileDto.selectedParticipations = [reviewed_participation]

        when:
        new VolunteerProfile(volunteer, volunteerProfileDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.NOT_ENOUGH_SELECTED_PARTICIPATIONS
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}