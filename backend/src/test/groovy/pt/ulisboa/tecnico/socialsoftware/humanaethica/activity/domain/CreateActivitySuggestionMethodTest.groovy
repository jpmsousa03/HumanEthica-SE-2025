package pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.dto.ActivitySuggestionDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.domain.Institution
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer
import pt.ulisboa.tecnico.socialsoftware.humanaethica.theme.domain.Theme
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler
import spock.lang.Unroll

import java.time.LocalDateTime

@DataJpaTest
class CreateActivitySuggestionMethodTest extends SpockTest {
    Institution institution = Mock()
    Volunteer volunteer = Mock()
    ActivitySuggestion otherActivitySuggestion = Mock()

    def activitySuggestionDto

    def setup() {
        given: "activity suggestion info"
         activitySuggestionDto = new ActivitySuggestionDto()
         activitySuggestionDto.name = ACTIVITY_NAME_1
         activitySuggestionDto.region = ACTIVITY_REGION_1
         activitySuggestionDto.participantsNumberLimit = 2
         activitySuggestionDto.description = ACTIVITY_DESCRIPTION_1
         activitySuggestionDto.startingDate = DateHandler.toISOString(IN_TEN_DAYS)
         activitySuggestionDto.endingDate = DateHandler.toISOString(IN_TWELVE_DAYS)
         activitySuggestionDto.applicationDeadline = DateHandler.toISOString(IN_SEVEN_DAYS)
    }

    def "create activity suggestion with all the requirements"() {
        given:
        otherActivitySuggestion.getName() >> ACTIVITY_NAME_2
        volunteer.getSuggestedActivities() >> [otherActivitySuggestion]

        when:
        def result = new ActivitySuggestion(institution, volunteer ,activitySuggestionDto)

        then: "check result"

        result.getInstitution() == institution
        result.getVolunteer() == volunteer
        result.getName() == ACTIVITY_NAME_1
        result.getRegion() == ACTIVITY_REGION_1
        result.getParticipantsNumberLimit() == 2
        result.getDescription() == ACTIVITY_DESCRIPTION_1
        result.getStartingDate() == IN_TEN_DAYS
        result.getEndingDate() == IN_TWELVE_DAYS
        result.getApplicationDeadline() == IN_SEVEN_DAYS

        and: "invocations"
        1 * volunteer.addSuggestedActivity(_)
    }


    @Unroll
    def "create activity suggestion and violate invariant description must be at least 10 characters long: description=#description"() {
        given:
         otherActivitySuggestion.getName() >> ACTIVITY_NAME_2
         volunteer.getSuggestedActivities() >> [otherActivitySuggestion]
        and: "an activity suggestion dto"
         activitySuggestionDto = new ActivitySuggestionDto()
         activitySuggestionDto.name = ACTIVITY_NAME_1
         activitySuggestionDto.region = ACTIVITY_REGION_1
         activitySuggestionDto.participantsNumberLimit = 2
         activitySuggestionDto.setDescription(description)
         activitySuggestionDto.startingDate = DateHandler.toISOString(IN_TEN_DAYS)
         activitySuggestionDto.endingDate = DateHandler.toISOString(IN_TWELVE_DAYS)
         activitySuggestionDto.applicationDeadline = DateHandler.toISOString(IN_SEVEN_DAYS)

        when:
        new ActivitySuggestion(institution, volunteer, activitySuggestionDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.ACTIVITY_SUGGESTION_DESCRIPTION_INVALID

        where:
        description << ["","1234","123456789"]
    }

    @Unroll
    def "create activity suggestion and violate invariants suggestion already exists"() {
        given:
            otherActivitySuggestion.getName() >> ACTIVITY_NAME_1
            volunteer.getSuggestedActivities() >> [otherActivitySuggestion]
    
        and: "an activity suggestion dto"
         activitySuggestionDto = new ActivitySuggestionDto()
         activitySuggestionDto.name = ACTIVITY_NAME_1
         activitySuggestionDto.region = ACTIVITY_REGION_1
         activitySuggestionDto.participantsNumberLimit = 2
         activitySuggestionDto.description= ACTIVITY_DESCRIPTION_1
         activitySuggestionDto.startingDate = DateHandler.toISOString(IN_TEN_DAYS)
         activitySuggestionDto.endingDate = DateHandler.toISOString(IN_TWELVE_DAYS)
         activitySuggestionDto.applicationDeadline = DateHandler.toISOString(IN_SEVEN_DAYS)

        when:
        new ActivitySuggestion(institution, volunteer, activitySuggestionDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.ACTIVITY_SUGGESTION_ALREADY_EXISTS
      }

    @Unroll
    def "create activity suggestion and violate invariants deadline before 7 days of creation date exists: deadline=#deadline"() {
        given:
         otherActivitySuggestion.getName() >> ACTIVITY_NAME_2
         volunteer.getSuggestedActivities() >> [otherActivitySuggestion]

        and: "an activity suggestion dto"
         activitySuggestionDto = new ActivitySuggestionDto()
         activitySuggestionDto.name = ACTIVITY_NAME_1
         activitySuggestionDto.region = ACTIVITY_REGION_1
         activitySuggestionDto.participantsNumberLimit = 2
         activitySuggestionDto.description= ACTIVITY_DESCRIPTION_1
         activitySuggestionDto.startingDate = DateHandler.toISOString(IN_TEN_DAYS)
         activitySuggestionDto.endingDate = DateHandler.toISOString(IN_TWELVE_DAYS)
         activitySuggestionDto.setApplicationDeadline(deadline instanceof LocalDateTime ? DateHandler.toISOString(deadline) : deadline as String)


        when:
        new ActivitySuggestion(institution, volunteer, activitySuggestionDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.ACTIVITY_SUGGESTION_APPLICATION_DEADLINE_INVALID
      
        where:
        deadline << [IN_ONE_DAY, IN_TWO_DAYS, IN_THREE_DAYS]
     }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}