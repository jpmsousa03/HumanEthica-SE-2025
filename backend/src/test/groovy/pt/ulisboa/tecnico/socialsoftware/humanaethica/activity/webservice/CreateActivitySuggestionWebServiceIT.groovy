package pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.webservice

import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import org.springframework.http.HttpStatus
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.dto.ActivitySuggestionDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CreateActivitySuggestionWebServiceIT extends SpockTest {
    @LocalServerPort
    private int port

    private ActivitySuggestionDto activitySuggestionDto
    private Integer institutionId

    def setup() {
        deleteAll()

        webClient = WebClient.create("http://localhost:" + port)
        headers = new HttpHeaders()
        headers.setContentType(MediaType.APPLICATION_JSON)

        def institution = institutionService.getDemoInstitution()
        institutionId = institution.getId()

        given: "activity suggestion info"
        activitySuggestionDto = createActivitySuggestionDto(ACTIVITY_NAME_1, ACTIVITY_REGION_1, 2, ACTIVITY_DESCRIPTION_1,
                IN_SEVEN_DAYS, IN_TEN_DAYS, IN_TWELVE_DAYS)
    }

    def "login as volunteer, and create an activitysuggestion"() {
        given:
        def auth = demoVolunteerLogin()
        when:
        def response = webClient.post()
                .uri('/institutions/' + institutionId + '/activitysuggestions')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(activitySuggestionDto)
                .retrieve()
                .bodyToMono(ActivitySuggestionDto.class)
                .block()

        then: "check response data"
        println "Response: ${response}" // Add this line
        response.name == ACTIVITY_NAME_1
        response.region == ACTIVITY_REGION_1
        response.participantsNumberLimit == 2
        response.description == ACTIVITY_DESCRIPTION_1
        response.startingDate == DateHandler.toISOString(IN_TEN_DAYS)
        response.endingDate == DateHandler.toISOString(IN_TWELVE_DAYS)
        response.applicationDeadline == DateHandler.toISOString(IN_SEVEN_DAYS)
        and: 'check database data'
        activitySuggestionRepository.count() == 1
        def activitySuggestion = activitySuggestionRepository.findAll().get(0)
        activitySuggestion.getName() == ACTIVITY_NAME_1
        activitySuggestion.getRegion() == ACTIVITY_REGION_1
        activitySuggestion.getParticipantsNumberLimit() == 2
        activitySuggestion.getDescription() == ACTIVITY_DESCRIPTION_1
        activitySuggestion.getStartingDate().withNano(0) == IN_TEN_DAYS.withNano(0)
        activitySuggestion.getEndingDate().withNano(0) == IN_TWELVE_DAYS.withNano(0)
        activitySuggestion.getApplicationDeadline().withNano(0) == IN_SEVEN_DAYS.withNano(0)

        cleanup:
        deleteAll()
    }


    def "login as a volunteer, and create an activity with error"() {
        given: 'a volunteer'
        demoVolunteerLogin()
        and: 'an invalid description'
        activitySuggestionDto.description = "12"

        expect: 'Institution exists before sending request'
        assert institutionRepository.existsById(institutionId) // Debugging

        when: 'the volunteer registers the activity'
        webClient.post()
                .uri('/institutions/' + institutionId + '/activitysuggestions')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(activitySuggestionDto)
                .retrieve()
                .bodyToMono(ActivitySuggestionDto.class)
                .block()

        then: "check response status"
        def error = thrown(WebClientResponseException)
        println("Error status code: " + error.statusCode) // Debugging
        error.statusCode == HttpStatus.BAD_REQUEST // Expected: 400, Check if it's actually 404
        activitySuggestionRepository.count() == 0

        cleanup:
        deleteAll()
    }


    def "login as member, and fails to create an activity"() {
        given: 'a member'
        demoMemberLogin()

        when: 'the member registers the activity'
        webClient.post()
                .uri('/institutions/' + institutionId + '/activitysuggestions')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(activitySuggestionDto)
                .retrieve()
                .bodyToMono(ActivitySuggestionDto.class)
                .block()

        then: "an error is returned"
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.FORBIDDEN
        activitySuggestionRepository.count() == 0

        cleanup:
        deleteAll()
    }
}
