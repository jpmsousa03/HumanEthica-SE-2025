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
        given: "A volunteer with a profile in the database"
        volunteer = new Volunteer(USER_1_NAME, USER_1_USERNAME, USER_1_EMAIL, AuthUser.Type.NORMAL, State.APPROVED)
        userRepository.save(volunteer)
        volunteer_id = volunteer.getId()
        volunteerProfileDto = new VolunteerProfileDto()
        volunteerProfileDto.id = volunteer_id
        volunteerProfileDto.shortBio = SHORT_BIO

        def volunteerProfile = new VolunteerProfile(volunteer, volunteerProfileDto)
        volunteerProfileRepository.save(volunteerProfile)

        and: "An activity"
        def institution = institutionService.getDemoInstitution()
        def activityDto = createActivityDto(ACTIVITY_NAME_1, ACTIVITY_REGION_1, 1, ACTIVITY_DESCRIPTION_1,
                THREE_DAYS_AGO, TWO_DAYS_AGO, ONE_DAY_AGO, null)
        activity = new Activity(activityDto, institution, [])
        activityRepository.save(activity)
    }

    def "Create a profile for a new volunteer"() {
        given: "A different volunteer"
        def anotherVolunteer = new Volunteer(USER_2_NAME, USER_2_USERNAME, USER_2_EMAIL, AuthUser.Type.NORMAL, State.APPROVED)
        userRepository.save(anotherVolunteer)
        def anotherVolunteerId = anotherVolunteer.getId()

        and: "A reviewed participation"
        def participationDto = new ParticipationDto()
        participationDto.memberRating = RATING_1
        participationDto.memberReview = MEMBER_REVIEW

        def participation = createParticipation(activity, anotherVolunteer, participationDto)
        participationRepository.save(participation)
        participationDto.id = participation.getId()
        anotherVolunteer.setParticipations([participation])


        and: "Profile data"
        def profileDto = new VolunteerProfileDto()
        profileDto.id = anotherVolunteerId
        profileDto.shortBio = SHORT_BIO
        profileDto.selectedParticipations = [participationDto]

        when: "Create volunteer profile"
        volunteerProfileService.createVolunteerProfile(anotherVolunteerId, profileDto)
        def result = volunteerProfileRepository.getVolunteerProfileById(anotherVolunteerId)

        then: "success"
        result.id == anotherVolunteerId
        result.shortBio == SHORT_BIO
        result.selectedParticipations == [participation]
        result.getNumTotalParticipations() == 1
    }

    def "Cannot create a profile for a volunteer that already has one"() {
        when:
        volunteerProfileService.createVolunteerProfile(volunteer_id, volunteerProfileDto)

        then:
        def error = thrown(HEException)
        error.errorMessage == ErrorMessage.PROFILE_ALREADY_EXISTS
    }

    @Unroll
    def "Invalid argument: userId=#userId"() {
        given:
        def profileDto = new VolunteerProfileDto()

        when:
        volunteerProfileService.createVolunteerProfile(userId, profileDto)

        then:
        def error = thrown(HEException)
        error.errorMessage == ErrorMessage.USER_NOT_FOUND

        where:
        userId << [null, VOLUNTEER_ID]
    }

    def "Cannot create a profile with selected participations that are not in the database"() {
        given: "volunteer"
        def anotherVolunteer = new Volunteer(USER_2_NAME, USER_2_USERNAME, USER_2_EMAIL, AuthUser.Type.NORMAL, State.APPROVED)
        userRepository.save(anotherVolunteer)
        def anotherVolunteerId = anotherVolunteer.getId()

        and: "Participation from other volunteer"
        def participationDto = new ParticipationDto()
        participationDto.memberRating = RATING_1
        participationDto.memberReview = MEMBER_REVIEW

        def participation = createParticipation(activity, volunteer, participationDto)

        and: "Profile data"
        def profileDto = new VolunteerProfileDto()
        profileDto.id = anotherVolunteerId
        profileDto.shortBio = SHORT_BIO
        profileDto.selectedParticipations = [participationDto]

        when:
        volunteerProfileService.createVolunteerProfile(anotherVolunteerId, profileDto)

        then:
        def error = thrown(HEException)
        error.errorMessage == ErrorMessage.INVALID_OR_UNEXISTING_PARTICIPATIONS
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}
