/*
package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteer_profile.domain

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import spock.lang.Unroll
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.domain.Participation

import spock.lang.*

@DataJpaTest
class CreateVolunteerProfileTest extends SpockTest {

    Volunteer volunteer = Mock()
    Volunteer another_volunteer = Mock()
    Activity activity = Mock()
    Participation participation = Mock()
    Participation another_participation = Mock()
    Participation third_participation = Mock()

    def "Create volunteer profile as a volunteer: "() {
        given: "volunteer profile"
        def profile = new VolunteerProfile(SHORT_BIO, volunteer, PARTICIPATIONS_LIST)

        and: "set volunteer behavior"
        volunteer.getId() >> ID

        when: "Creating profile"
        volunteer.createProfile(SHORT_BIO, PARTICIPATIONS_LIST)
        
        then:
        1 * volunteer.createProfile(SHORT_BIO, PARTICIPATIONS_LIST)

        and:
        volunteer.getProfile() >> profile
        volunteer.getProfile().getShortBio() == SHORT_BIO
        volunteer.getProfile().getVolunteer() == volunteer
        volunteer.getProfile().getId() == volunteer.getId()
        volunteer.getProfile().getSelectedParticipations() == PARTICIPATIONS_LIST
    }

    @Unroll
    def "Create volunteer profile and violate short bio lenght invariance: "() {
        when:
        new VolunteerProfile(shortBio, volunteer)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == errorMessage

        where:
        shortBio          || errorMessage
        "short"           || ErrorMessage.SHORT_BIO_SHOULD_BE_AT_LEAST_TEN_CHARACTERS_LONG
        "123456789"       || ErrorMessage.SHORT_BIO_SHOULD_BE_AT_LEAST_TEN_CHARACTERS_LONG
        "valid short bio" || null

    }

    @Unroll
    def "Create volunteer profile with unreviewed participations to select"() {
        given: "volunteer with one unreviewed participation"
        participation.getVolunteer() >> volunteer
        another_participation.getVolunteer() >> volunteer
        participation.getVolunteerReview() >> null
        participation.getVolunteerReview() >> REVIEW
        volunteer.getParticipations() >> [participation]

        when:
        new VolunteerProfile(SHORT_BIO, volunteer, participations)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == errorMessage

        where:
        participations                         || errorMessage
        [participation]                        || ErrorMessage.ALL_SELECTED_PARTICIPATIONS_MUST_BE_REVIEWED
        [another_participation]                || null
        [participation, another_participation] || ErrorMessage.ALL_SELECTED_PARTICIPATIONS_MUST_BE_REVIEWED
    }

    @Unroll
    def "Create volunteer profile with participations from others"() {
        given:
        participation.getVolunteer() >> volunteer
        another_participation.getVolunteer() >> another_volunteer
        participation.getVolunteerReview() >> REVIEW
        another_participation.getVolunteerReview() >> REVIEW_2

        when:
        new VolunteerProfile(SHORT_BIO, volunteer, participations)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == errorMessage

        where:
        participations                         || errorMessage
        [participation]                        || null
        [another_participation]                || ErrorMessage.PARTICIPATIONS_NOT_FROM_VOLUNTEER
        [participation, another_participation] || ErrorMessage.PARTICIPATIONS_NOT_FROM_VOLUNTEER
    }

    @Unroll
    def "Create volunteer profile with not enough selected participations: "() {
        given:
        volunteer.getParticipations() >> [participation, another_participation, third_participation]
        participation.getVolunteer() >> volunteer
        another_participation.getVolunteer() >> volunteer
        third_participation.getVolunteer() >> volunteer
        participation.getVolunteerReview() >> REVIEW
        another_participation.getVolunteerReview() >> REVIEW_2
        third_participation.getVolunteerReview() >> null

        when:
        new VolunteerProfile(SHORT_BIO, volunteer, participations)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == errorMessage

        where:
        participations                         || errorMessage
        []                                     || ErrorMessage.NOT_ENOUGH_SELECTED_PARTICIPATIONS
        [participation]                        || null
        [participation, another_participation] || null
    }

}

TO-DO fix this test using the new constructor -> Move creation of profile by volunteer to the service layer
ADD test for adding and removing participations

*/