package pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.service

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.theme.dto.ThemeDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.theme.domain.Theme
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler
import spock.lang.Unroll

@DataJpaTest
class CreateActivitySuggestionServiceTest extends SpockTest {
    public static final String EXIST = "exist"
    public static final String NO_EXIST = "noExist"

    def institution
    def volunteer

    def setup() {
        volunteer = authUserService.loginDemoVolunteerAuth().getUser();
        institution = institutionService.getDemoInstitution();
    }

    def "create activitySuggestion"() {
        given: "an activity suggestion dto"

        def activitySuggestionDto = createActivitySuggestionDto(ACTIVITY_NAME_1, ACTIVITY_DESCRIPTION_1, ACTIVITY_REGION_1, IN_ONE_DAYS, IN_TWO_DAYS, IN_THREE_DAYS)

        when:
        def result = activitySuggestionService.registerActivitySuggestion(institution, volunteer ,activitySuggestionDto)

        then: "the returned data is correct"
        result.name == ACTIVITY_NAME_1
        result.description == ACTIVITY_DESCRIPTION_1
        result.applicationDeadline == DateHandler.toISOString(IN_ONE_DAYS)
        result.startingDate == DateHandler.toISOString(IN_TWO_DAYS)
        result.endingDate == DateHandler.toISOString(IN_THREE_DAYS)
        result.getState() == ActivitySuggestion.State.APPROVED.name()
        and: "the activity is saved in the database"
        activitySuggestionRepository.findAll().size() == 1
        and: "the stored data is correct"
        def storedActivitySuggestion = activitySuggestionRepository.findById(result.id).get()
        storedActivity.name == ACTIVITY_NAME_1
        storedActivity.region == ACTIVITY_REGION_1
        storedActivity.participantsNumberLimit == 1
        storedActivity.description == ACTIVITY_DESCRIPTION_1
        storedActivity.startingDate == IN_TWO_DAYS
        storedActivity.endingDate == IN_THREE_DAYS
        storedActivity.applicationDeadline == IN_ONE_DAY
        storedActivity.institution.id == institution.id
    }

        @Unroll
    def 'invalid arguments: name=#name | volunteerId=#volunteerId'() {
        given: "an activity dto"

        def activitySuggestionDto = createActivitySuggestionDto(name,ACTIVITY_REGION_1,1,ACTIVITY_DESCRIPTION_1,
                IN_ONE_DAY,IN_TWO_DAYS,IN_THREE_DAYS)

        when:
        activitySuggestionService.registerSuggestionActivity(getVolunteerId(volunteerId), activitySuggestionDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == errorMessage
        and: "no activitySuggestion is stored in the database"
        activitySuggestionRepository.findAll().size() == 0

        where:
        name            | volunteerId || errorMessage
        null            | EXIST       || ErrorMessage.ACTIVITY_NAME_INVALID
        ACTIVITY_NAME_1 | null        || ErrorMessage.USER_NOT_FOUND
        ACTIVITY_NAME_1 | NO_EXIST    || ErrorMessage.USER_NOT_FOUND
  } 

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}