package pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.webservice

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import org.springframework.http.HttpStatus
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.ActivitySuggestion
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.dto.ActivitySuggestionDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Member
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.domain.Institution
import pt.ulisboa.tecnico.socialsoftware.humanaethica.theme.domain.Theme
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class getActivitySuggestionsWebServiceIT extends SpockTest {
    @LocalServerPort
    private int port
    def institution

    def setup() {
        deleteAll()

        webClient = WebClient.create("http://localhost:" + port)
        headers = new HttpHeaders()
        headers.setContentType(MediaType.APPLICATION_JSON)

        institution = institutionService.getDemoInstitution()

        def volunteer = createVolunteer(USER_1_NAME, USER_1_PASSWORD, USER_1_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)
        given: "activity info"
        def activitySuggestionDto = createActivitySuggestionDto(ACTIVITY_NAME_1, ACTIVITY_REGION_1 , 3, ACTIVITY_DESCRIPTION_1, IN_SEVEN_DAYS, IN_TEN_DAYS, IN_TWELVE_DAYS)
        and: "an activity"
        def activitySuggestion = new ActivitySuggestion(institution, volunteer, activitySuggestionDto)
        activitySuggestionRepository.save(activitySuggestion)
        and: 'another activitySuggestion'
        activitySuggestionDto.name = ACTIVITY_NAME_2
        activitySuggestion = new ActivitySuggestion(institution, volunteer, activitySuggestionDto)
        activitySuggestionRepository.save(activitySuggestion)

    }

    def "get activities"() {
        given: 'a member'
        demoMemberLogin()
        when:
        def response = webClient.get()
                .uri('/institutions/' + institution.getId() + '/activitysuggestions')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .retrieve()
                .bodyToFlux(ActivitySuggestionDto.class)
                .collectList()
                .block()

        then: "check response"
        response.size() == 2
        response.get(1).name == ACTIVITY_NAME_2
        response.get(1).region == ACTIVITY_REGION_1
        response.get(1).participantsNumberLimit == 3
        response.get(1).description == ACTIVITY_DESCRIPTION_1
        DateHandler.toLocalDateTime(response.get(1).startingDate).withNano(0) == IN_TEN_DAYS.withNano(0)
        DateHandler.toLocalDateTime(response.get(1).endingDate).withNano(0) == IN_TWELVE_DAYS.withNano(0)
        DateHandler.toLocalDateTime(response.get(1).applicationDeadline).withNano(0) == IN_SEVEN_DAYS.withNano(0)

        cleanup:
        deleteAll()
    }

        def "member try to get activities from institution they are not a member"() {
        given: 'a member'
        def otherInstitution = new Institution(INSTITUTION_1_NAME, INSTITUTION_1_EMAIL, INSTITUTION_1_NIF)
        institutionRepository.save(otherInstitution)
        def otherMember = createMember(USER_1_NAME,USER_1_USERNAME,USER_1_PASSWORD,USER_1_EMAIL, AuthUser.Type.NORMAL, otherInstitution, User.State.APPROVED)
        normalUserLogin(USER_1_USERNAME, USER_1_PASSWORD)

        when:
        def response = webClient.get()
                .uri('/institutions/' + institution.getId() + '/activitysuggestions')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .retrieve()
                .bodyToFlux(ActivitySuggestionDto.class)
                .collectList()
                .block()

        then: "check response"
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.FORBIDDEN

        cleanup:
        deleteAll()
    }

        def "volunteer fails to get activities"() {
        given: 'a volunteer'
        demoVolunteerLogin()
        when:
        def response = webClient.get()
                .uri('/institutions/' + institution.getId() + '/activitysuggestions')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .retrieve()
                .bodyToFlux(ActivitySuggestionDto.class)
                .collectList()
                .block()

        then: "check response"
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.FORBIDDEN
        
        cleanup:
        deleteAll()
    }


}
