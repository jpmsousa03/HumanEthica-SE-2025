package pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.service

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.VolunteerProfile

import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.dto.ParticipationDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.dto.VolunteerProfileDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User.State

import spock.lang.*

@DataJpaTest
class CreateVolunteerProfileServiceTest extends SpockTest {

    def volunteer
    def volunteerProfileDto
    def volunteer_id
    def activity

    def setup() {
        given: "volunteer with a profile on the database"
        volunteer = new Volunteer(USER_1_NAME, USER_1_USERNAME, USER_1_EMAIL, AuthUser.Type.NORMAL, State.APPROVED)
        userRepository.save(volunteer)
        volunteer_id = volunteer.getId()
        volunteerProfileDto = new VolunteerProfileDto()
        volunteerProfileDto.id = volunteer_id
        volunteerProfileDto.shortBio = SHORT_BIO

        def volunteerProfile = new VolunteerProfile(volunteer, volunteerProfileDto)
        volunteerProfileRepository.save(volunteerProfile)

        and: "an activity"
        def institution = institutionService.getDemoInstitution()
        def activityDto = createActivityDto(ACTIVITY_NAME_1,ACTIVITY_REGION_1,1,ACTIVITY_DESCRIPTION_1,
                THREE_DAYS_AGO,TWO_DAYS_AGO,ONE_DAY_AGO,null)
        activity = new Activity(activityDto, institution, new ArrayList<>())
        activityRepository.save(activity)

    }

    def "Create a profile for a volunteer"() {
        given: "another volunteer"
        def another_volunteer = new Volunteer(USER_2_NAME, USER_2_USERNAME, USER_2_EMAIL, AuthUser.Type.NORMAL, State.APPROVED)
        userRepository.save(another_volunteer)
        def id = another_volunteer.getId()

        and: "participation where he participated"
        def participationDto = new ParticipationDto()
        participationDto.memberRating = RATING_1
        participationDto.memberReview = MEMBER_REVIEW
        def participation = createParticipation(activity, another_volunteer, participationDto)

        another_volunteer.setParticipations([participation])

        and: "profile data"
        def profileDto = new VolunteerProfileDto()
        profileDto.id = another_volunteer.getId()
        profileDto.shortBio = SHORT_BIO
        profileDto.selectedParticipations = [participation]

        when:
        volunteerProfileService.createVolunteerProfile(id, profileDto)
        def result = volunteerProfileRepository.getVolunteerProfileById(id)

        then:
        result.getId() == id
        result.getShortBio() == SHORT_BIO
        result.getSelectedParticipations() == [participation]
        result.getParticipations() == 1
    }

    def "Create a profile for a volunteer with already a profile"() {
        when:
        volunteerProfileService.createVolunteerProfile(volunteer_id, volunteerProfileDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.PROFILE_ALREADY_EXISTS
    }

    @Unroll
    def "invalid argument: userId=#userId"() {
        given: "volunteer not in the database"
        def volunteerProfileDto = new VolunteerProfileDto()

        when:
        volunteerProfileService.createVolunteerProfile(userId, volunteerProfileDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.USER_NOT_FOUND

        where:
        userId << [null, VOLUNTEER_ID]
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}

    def "create a profile with selected participations that are not in the database"() {
        given: "another volunteer"
        def another_volunteer = new Volunteer(USER_2_NAME, USER_2_USERNAME, USER_2_EMAIL, AuthUser.Type.NORMAL, State.APPROVED)
        userRepository.save(another_volunteer)
        def id = another_volunteer.getId()

        and: "participation not in database (not associated with the volunteer)"
        def participationDto = new ParticipationDto()
        participationDto.memberRating = RATING_1
        participationDto.memberReview = MEMBER_REVIEW
        def participation = createParticipation(activity, volunteer, participationDto)

        and: "profile data"
        def profileDto = new VolunteerProfileDto()
        profileDto.id = id
        profileDto.shortBio = SHORT_BIO
        profileDto.selectedParticipations = [participation]

        when:
        volunteerProfileService.createVolunteerProfile(id, profileDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.INVALID_OR_UNEXISTING_PARTICIPATIONS
    }
}