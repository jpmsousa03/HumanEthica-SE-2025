package pt.ulisboa.tecnico.socialsoftware.humanaethica.user.webservice

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest

import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.dto.VolunteerProfileDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.dto.ParticipationDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User.State

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CreateVolunteerProfileWebServiceIT extends SpockTest {
    @LocalServerPort
    private int port

    def volunteerProfileDto

    def setup() {
        deleteAll()

        webClient = WebClient.create("http://localhost:" + port)
        headers = new HttpHeaders()
        headers.setContentType(MediaType.APPLICATION_JSON)

        volunteerProfileDto = new VolunteerProfileDto()
        volunteerProfileDto.shortBio = SHORT_BIO

    }

    def "login as volunteer, and create a profile"() {
        given:
        def volunteer = demoVolunteerLogin()
        volunteerProfileDto.id = volunteer.getId()
        volunteerProfileDto.selectedParticipations
        def id = volunteer.getId()

        when:
        def response = webClient.post()
                .uri('/volunteers')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(volunteerProfileDto)
                .retrieve()
                .bodyToMono(VolunteerProfileDto.class)
                .block()

        then: "check response data"
        response.getId() == volunteer.getId()
        response.getShortBio() == SHORT_BIO
        response.getSelectedParticipations() == []
        and: "check on database"
        volunteerProfileRepository.count() == 1
        def profile = volunteerProfileService.getVolunteerProfile(volunteer.getId())
        profile.getId() == volunteer.getId()
        profile.getShortBio() == SHORT_BIO
        profile.getSelectedParticipations() == []

        cleanup:
        deleteAll()
    }

    def "login as volunteer, and create a profile with un-existing participations"() {
        given:
        def volunteer = demoVolunteerLogin()
        volunteerProfileDto.id = volunteer.getId()
        volunteerProfileDto.shortBio = SHORT_BIO

        and: "invalid participation"
        def institution = institutionService.getDemoInstitution()
        def activityDto = createActivityDto(ACTIVITY_NAME_1,ACTIVITY_REGION_1,1,ACTIVITY_DESCRIPTION_1,
                THREE_DAYS_AGO,TWO_DAYS_AGO,ONE_DAY_AGO,null)
        def activity = new Activity(activityDto, institution, new ArrayList<>())
        activityRepository.save(activity)

        def another_volunteer = new Volunteer(USER_2_NAME, USER_2_USERNAME, USER_2_EMAIL, AuthUser.Type.NORMAL, State.APPROVED)
        userRepository.save(another_volunteer)

        def participationDto = new ParticipationDto()
        participationDto.memberRating = RATING_1
        participationDto.memberReview = MEMBER_REVIEW
        def participation = createParticipation(activity, another_volunteer, participationDto)

        another_volunteer.setParticipations([participation])

        volunteerProfileDto.selectedParticipations = [participation]

        when:
        def response = webClient.post()
                .uri('/volunteers')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(volunteerProfileDto)
                .retrieve()
                .bodyToMono(VolunteerProfileDto.class)
                .block()

        then:
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.BAD_REQUEST
        volunteerProfileRepository.count() == 0

        cleanup:
        deleteAll()
    }

    def "login as volunteer, and create a profile with error"() {
        given:
        def volunteer = demoVolunteerLogin()
        def id = volunteer.getId()
        volunteerProfileDto.id = id


        and:
        volunteerProfileDto.shortBio = " "

        when:
        def response = webClient.post()
                .uri('/volunteers')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(volunteerProfileDto)
                .retrieve()
                .bodyToMono(VolunteerProfileDto.class)
                .block()

        then:
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.BAD_REQUEST
        volunteerProfileRepository.count() == 0

        cleanup:
        deleteAll()
    }

    def "login as member, and create a volunteer profile"() {
        given:
        def user = demoMemberLogin()
        def id = user.getId()
        volunteerProfileDto.id = id

        when:
        def response = webClient.post()
                .uri('/volunteers')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(volunteerProfileDto)
                .retrieve()
                .bodyToMono(VolunteerProfileDto.class)
                .block()

        then: "an error is returned"
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.FORBIDDEN
        volunteerProfileRepository.count() == 0

        cleanup:
        deleteAll()
    }

    def "login as admin, and create a volunteer profile"() {
        given:
        def user = demoAdminLogin()
        def id = user.getId()
        volunteerProfileDto.id = id

        when:
        def response = webClient.post()
                .uri('/volunteers')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(volunteerProfileDto)
                .retrieve()
                .bodyToMono(VolunteerProfileDto.class)
                .block()

        then: "an error is returned"
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.FORBIDDEN
        volunteerProfileRepository.count() == 0

        cleanup:
        deleteAll()
    }
}