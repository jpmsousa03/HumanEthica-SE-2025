package pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.service

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.ActivitySuggestion

@DataJpaTest
class GetActivitySuggestionServiceTest extends SpockTest {

    def setup(){
        def institution = institutionService.getDemoInstitution()
        def volunteer = authUserService.loginDemoVolunteerAuth().getUser()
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

    def 'get two activity suggestions' (){
        when:
        def result = activitySuggestionService.getActivitySuggestionsByInstitution(institution.getId())

        then:
        result.size() == 2
        result.get(0).name == ACTIVITY_NAME_1
        result.get(1).name == ACTIVITY_NAME_2
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}
