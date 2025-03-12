package pt.ulisboa.tecnico.socialsoftware.humanaethica.user.webservice

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest

import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.dto.VolunteerProfileDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.VolunteerProfile
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User.State

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GetVolunteerProfileWebServiceIT extends SpockTest {
    @LocalServerPort
    private int port

    def volunteer_id
    def volunteer

    def setup() {
        deleteAll()

        webClient = WebClient.create("http://localhost:" + port)
        headers = new HttpHeaders()
        headers.setContentType(MediaType.APPLICATION_JSON)

        given: "volunteer profile in the database"
        volunteer = new Volunteer(USER_1_NAME, USER_1_USERNAME, USER_1_EMAIL, AuthUser.Type.NORMAL, State.APPROVED)
        userRepository.save(volunteer)
        volunteer_id = volunteer.getId()

        def volunteerProfileDto = new VolunteerProfileDto()
        volunteerProfileDto.id = volunteer_id
        volunteerProfileDto.shortBio = SHORT_BIO
        volunteerProfileDto.selectedParticipations = []
        def volunteerProfile = new VolunteerProfile(volunteer, volunteerProfileDto)

        volunteerProfileRepository.save(volunteerProfile)

    }

    def "login as volunteer, and search for an existing profile"() {
        given:
        demoVolunteerLogin()

        when:
        def response = webClient.get()
                .uri('/volunteers/' + volunteer_id)
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .retrieve()
                .bodyToMono(VolunteerProfileDto.class)
                .block()

        then: "check response data"
        response.getId() == volunteer_id
        response.getShortBio() == SHORT_BIO
        response.getSelectedParticipations() == []
        and: "check on database"
        volunteerProfileRepository.count() == 1
        def profile = volunteerProfileService.getVolunteerProfile(volunteer.getId())
        profile.getId() == volunteer_id
        profile.getShortBio() == SHORT_BIO
        profile.getSelectedParticipations() == []

        cleanup:
        deleteAll()
    }

    def "don't login and search for an existing profile"() {
        when:
        def response = webClient.get()
                .uri('/volunteers/' + volunteer_id)
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .retrieve()
                .bodyToMono(VolunteerProfileDto.class)
                .block()

        then: "check response data"
        response.getId() == volunteer_id
        response.getShortBio() == SHORT_BIO
        response.getSelectedParticipations() == []
        and: "check on database"
        volunteerProfileRepository.count() == 1
        def profile = volunteerProfileService.getVolunteerProfile(volunteer.getId())
        profile.getId() == volunteer_id
        profile.getShortBio() == SHORT_BIO
        profile.getSelectedParticipations() == []

        cleanup:
        deleteAll()
    }

    def "don't login search for an un-existing profile"() {
        when:
        def response = webClient.get()
                .uri('/volunteers/' + VOLUNTEER_ID)
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .retrieve()
                .bodyToMono(VolunteerProfileDto.class)
                .block()

        then: "an error is returned"
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.BAD_REQUEST

        cleanup:
        deleteAll()
    }

    def "login as member, and search for an un-existing profile"() {
        given:
        demoMemberLogin()

        when:
        def response = webClient.get()
                .uri('/volunteers/' + VOLUNTEER_ID)
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .retrieve()
                .bodyToMono(VolunteerProfileDto.class)
                .block()

        then: "an error is returned"
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.BAD_REQUEST

        cleanup:
        deleteAll()
    }
}