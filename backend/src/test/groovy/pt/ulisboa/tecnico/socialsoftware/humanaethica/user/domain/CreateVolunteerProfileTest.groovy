
package pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain;

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.TestConfiguration;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException;
import spock.lang.Unroll;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.domain.Participation;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.dto.ParticipationDto;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.enrollment.domain.Enrollment;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.assessment.domain.Assessment;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.dto.VolunteerProfileDto;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer;
import spock.lang.*;

@DataJpaTest
class CreateVolunteerProfileTest extends SpockTest {

    Volunteer volunteer = Mock()
    Volunteer another_volunteer = Mock()
    Enrollment enrollment = Mock()
    Assessment assessment = Mock()
    Activity activity = Mock()
    Participation reviewedParticipation = Mock()
    Participation another_reviewedParticipation = Mock()
    Participation unreviewedParticipation = Mock()
    VolunteerProfileDto volunteerProfileDto

    def setup() {
        given: "activity"
        activity.getId() >> ACTIVITY_ID

        and: "participations"
        reviewedParticipation.getId() >> 1
        reviewedParticipation.getActivity() >> activity
        reviewedParticipation.getVolunteer() >> volunteer
        reviewedParticipation.getVolunteerRating() >> RATING_1
        reviewedParticipation.getMemberReview() >> MEMBER_REVIEW
        reviewedParticipation.getVolunteerReview() >> MEMBER_REVIEW

        another_reviewedParticipation.getId() >> 2
        another_reviewedParticipation.getActivity() >> activity
        another_reviewedParticipation.getVolunteer() >> volunteer
        another_reviewedParticipation.getVolunteerRating() >> RATING_2
        another_reviewedParticipation.getMemberReview() >> MEMBER_REVIEW
        another_reviewedParticipation.getVolunteerReview() >> MEMBER_REVIEW

        unreviewedParticipation.getId() >> 3
        unreviewedParticipation.getActivity() >> activity
        unreviewedParticipation.getVolunteer() >> volunteer
        unreviewedParticipation.getVolunteerRating() >> null
        unreviewedParticipation.getMemberReview() >> null

        and: "volunteer"
        volunteer.getId() >> VOLUNTEER_ID
        volunteer.getEnrollments() >> [enrollment]
        volunteer.getAssessments() >> [assessment]
        volunteer.getParticipations() >> [reviewedParticipation, another_reviewedParticipation, unreviewedParticipation]

        and: "Volunteer profile info"
        volunteerProfileDto = new VolunteerProfileDto()
        volunteerProfileDto.id = volunteer.getId()
        volunteerProfileDto.shortBio = SHORT_BIO
        volunteerProfileDto.selectedParticipations = [new ParticipationDto(reviewedParticipation, User.Role.VOLUNTEER),
                                                      new ParticipationDto(another_reviewedParticipation, User.Role.VOLUNTEER)]

    }

    def "Create volunteer profile with valid data"() {
        when:
        def profile = new VolunteerProfile(volunteer, volunteerProfileDto)

        then:
        profile.getVolunteer() == volunteer
        profile.getShortBio() == SHORT_BIO
        profile.getSelectedParticipations().size() == 2
        profile.getNumTotalParticipations() == 3
        profile.getNumTotalEnrollments() == 1
        profile.getNumTotalAssessments() == 1
        profile.getAverageRating() == (RATING_1 + RATING_2)/2
    }

    @Unroll
    def "Invalid shortBio"() {
        given:
        volunteerProfileDto.shortBio = shortBio

        when:
        new VolunteerProfile(volunteer, volunteerProfileDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.SHORT_BIO_SHOULD_BE_AT_LEAST_TEN_CHARACTERS_LONG

        where:
        shortBio << [null, "shortBIO", "123456789"]
    }

    def "Unreviewed participations"() {
        given:
        volunteerProfileDto.selectedParticipations = [
                new ParticipationDto(reviewedParticipation, User.Role.VOLUNTEER),
                new ParticipationDto(unreviewedParticipation, User.Role.VOLUNTEER)
        ]

        when:
        new VolunteerProfile(volunteer, volunteerProfileDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.ALL_SELECTED_PARTICIPATIONS_MUST_BE_REVIEWED
    }

    def "Not enough selected participations"() {
        given:
        volunteerProfileDto.selectedParticipations = []

        when:
        new VolunteerProfile(volunteer, volunteerProfileDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.NOT_ENOUGH_SELECTED_PARTICIPATIONS
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}

