package pt.ulisboa.tecnico.socialsoftware.humanaethica.user.service

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException


import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.dto.ParticipationDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.VolunteerProfile
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.dto.VolunteerProfileDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User.State

import spock.lang.*

@DataJpaTest
class GetVolunteerProfileServiceTest extends SpockTest {

    def volunteer_id
    def volunteer
    def participationDto

    def setup() {
        given: "volunteer profile in the database"
        volunteer = new Volunteer(USER_1_NAME, USER_1_USERNAME, USER_1_EMAIL, AuthUser.Type.NORMAL, State.APPROVED)
        userRepository.save(volunteer)
        volunteer_id = volunteer.getId()

        def institution = institutionService.getDemoInstitution()
        def activityDto = createActivityDto(ACTIVITY_NAME_1,ACTIVITY_REGION_1,1,ACTIVITY_DESCRIPTION_1,
                THREE_DAYS_AGO,TWO_DAYS_AGO,ONE_DAY_AGO,null)
        def activity = new Activity(activityDto, institution, new ArrayList<>())
        activityRepository.save(activity)

        participationDto = new ParticipationDto()
        participationDto.memberRating = RATING_1
        participationDto.memberReview = MEMBER_REVIEW
        def participation = createParticipation(activity, volunteer, participationDto)
        volunteer.setParticipations([participation])
        participationRepository.save(participation)
        participationDto.id = participation.getId()

        def volunteerProfileDto = new VolunteerProfileDto()
        volunteerProfileDto.id = volunteer_id
        volunteerProfileDto.shortBio = SHORT_BIO
        volunteerProfileDto.selectedParticipations = [participationDto]

        def volunteerProfile = new VolunteerProfile(volunteer, volunteerProfileDto)

        volunteerProfileRepository.save(volunteerProfile)
    }

    def "get volunteer profile"() {
        when:
        def result = volunteerProfileService.getVolunteerProfile(volunteer_id)

        then:
        result.getId() == volunteer.getId()
        result.getShortBio() == SHORT_BIO
        result.getSelectedParticipations().size() == 1
        result.getSelectedParticipations().get(0).getId() == participationDto.getId()
    }

    @Unroll
    def "invalid user id"() {
        when:
        def result = volunteerProfileService.getVolunteerProfile(id)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.USER_NOT_FOUND

        where:
        id << [VOLUNTEER_ID_2, null]
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}