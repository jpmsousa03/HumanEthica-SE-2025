package pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.service

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.theme.dto.ThemeDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.theme.domain.Theme
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.ActivitySuggestion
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

        def activitySuggestionDto = createActivitySuggestionDto(ACTIVITY_NAME_1, ACTIVITY_REGION_1 , 3, ACTIVITY_DESCRIPTION_1, IN_SEVEN_DAYS, IN_TEN_DAYS, IN_TWELVE_DAYS)

        when:
        def result = activityService.createActivitySuggestion(volunteer.id, institution.id, activitySuggestionDto)

        then: "the returned data is correct"
        result.name == ACTIVITY_NAME_1
        result.region == ACTIVITY_REGION_1
        result.description == ACTIVITY_DESCRIPTION_1
        result.applicationDeadline == DateHandler.toISOString(IN_SEVEN_DAYS)
        result.startingDate == DateHandler.toISOString(IN_TEN_DAYS)
        result.endingDate == DateHandler.toISOString(IN_TWELVE_DAYS)
        result.getState() == ActivitySuggestion.State.IN_REVIEW.name()
        and: "the activity is saved in the database"
        activitySuggestionRepository.findAll().size() == 1
        and: "the stored data is correct"
        def activitySuggestion = activitySuggestionRepository.findById(result.id).get()
        activitySuggestion.name == ACTIVITY_NAME_1
        activitySuggestion.region == ACTIVITY_REGION_1
        activitySuggestion.participantsNumberLimit == 3
        activitySuggestion.description == ACTIVITY_DESCRIPTION_1
        activitySuggestion.startingDate == IN_TEN_DAYS
        activitySuggestion.endingDate == IN_TWELVE_DAYS
        activitySuggestion.applicationDeadline == IN_SEVEN_DAYS
        activitySuggestion.institution.id == institution.id
        activitySuggestion.volunteer.id == volunteer.id
        activitySuggestion.getState() == ActivitySuggestion.State.IN_REVIEW
    }

        @Unroll
    def 'invalid arguments: description=#description | volunteerId=#volunteerId | institutionId=#institutionId'() {
        given: "an activity dto"

        def activitySuggestionDto = createActivitySuggestionDto(ACTIVITY_NAME_1,ACTIVITY_REGION_1,1, ACTIVITY_DESCRIPTION_1,
                IN_SEVEN_DAYS, IN_TEN_DAYS, IN_TWELVE_DAYS)

        when:
        activityService.createActivitySuggestion(getVolunteerId(volunteerId), getInstitutionId(institutionId), activitySuggestionDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == errorMessage
        and: "no activitySuggestion is stored in the database"
        activitySuggestionRepository.findAll().size() == 0

        where:
        description            | volunteerId | institutionId  || errorMessage
        ACTIVITY_DESCRIPTION_1 | null        | EXIST          || ErrorMessage.USER_NOT_FOUND         // Null volunteerId
        ACTIVITY_DESCRIPTION_1 | NO_EXIST    | EXIST          || ErrorMessage.USER_NOT_FOUND         // Non-existent volunteer
        ACTIVITY_DESCRIPTION_1 | EXIST       | null           || ErrorMessage.INSTITUTION_NOT_FOUND  // Null institutionId
        ACTIVITY_DESCRIPTION_1 | EXIST       | NO_EXIST       || ErrorMessage.INSTITUTION_NOT_FOUND  // Non-existent institution

  } 


 def 'invalid arguments: an activity dto=null '() {
        given: "an activity dto"

        def activitySuggestionDto = null

        when:
        activityService.createActivitySuggestion(volunteer.id, institution.id, activitySuggestionDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.ACTIVITY_SUGGESTION_INVALID
        and: "no activitySuggestion is stored in the database"
        activitySuggestionRepository.findAll().size() == 0
  } 


    def getVolunteerId(volunteerId) {
        if (volunteerId == EXIST)
            return volunteer.id
        else if (volunteerId == NO_EXIST)
            return 222
        else
            return null
    }

    def getInstitutionId(institutionId) {
        if (institutionId == EXIST)
            return institution.id
        else if (institutionId == NO_EXIST)
            return 222
        else
            return null
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}