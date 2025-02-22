package pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.dto;

import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.ActivitySuggestion;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.dto.InstitutionDto;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler;

public class ActivitySuggestionDto {
    private Integer id;
    private String name;
    private String region;
    private Integer participantsNumberLimit;
    private String description;
    private String startingDate;
    private String endingDate;
    private String applicationDeadline;
    private String state;
    private String creationDate;
    private InstitutionDto institution;
    private Volunteer volunteer;

    public ActivitySuggestionDto() {}

    public ActivitySuggestionDto(ActivitySuggestion activitySuggestion, boolean deepCopyVolunteer) {
        this.id = activitySuggestion.getId();
        this.name = activitySuggestion.getName();
        this.region = activitySuggestion.getRegion();
        this.participantsNumberLimit = activitySuggestion.getParticipantsNumberLimit();
        this.description = activitySuggestion.getDescription();
        this.state = activitySuggestion.getState().name();
        this.creationDate = DateHandler.toISOString(activitySuggestion.getCreationDate());
        this.startingDate = DateHandler.toISOString(activitySuggestion.getStartingDate());
        this.endingDate = DateHandler.toISOString(activitySuggestion.getEndingDate());
        this.applicationDeadline = DateHandler.toISOString(activitySuggestion.getApplicationDeadline());
        
        if (activitySuggestion.getInstitution() != null) {
            this.institution = new InstitutionDto(activitySuggestion.getInstitution());
        }

        if (deepCopyVolunteer && activitySuggestion.getVolunteer() != null) {
            this.volunteer = new Volunteer(activitySuggestion.getVolunteer()); // Ensure Volunteer has a copy constructor
        }
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public Integer getParticipantsNumberLimit() { return participantsNumberLimit; }
    public void setParticipantsNumberLimit(Integer participantsNumberLimit) { this.participantsNumberLimit = participantsNumberLimit; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getCreationDate() { return creationDate; }
    public void setCreationDate(String creationDate) { this.creationDate = creationDate; }

    public String getStartingDate() { return startingDate; }
    public void setStartingDate(String startingDate) { this.startingDate = startingDate; }

    public String getEndingDate() { return endingDate; }
    public void setEndingDate(String endingDate) { this.endingDate = endingDate; }

    public String getApplicationDeadline() { return applicationDeadline; }
    public void setApplicationDeadline(String applicationDeadline) { this.applicationDeadline = applicationDeadline; }

    public InstitutionDto getInstitution() { return institution; }
    public void setInstitution(InstitutionDto institution) { this.institution = institution; }

    public Volunteer getVolunteer() { return volunteer; }
    public void setVolunteer(Volunteer volunteer) { this.volunteer = volunteer; }

    @Override
    public String toString() {
        return "ActivitySuggestionDto{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", region='" + region + '\'' +
                ", participantsNumberLimit=" + participantsNumberLimit +
                ", description='" + description + '\'' +
                ", startingDate='" + startingDate + '\'' +
                ", endingDate='" + endingDate + '\'' +
                ", applicationDeadline='" + applicationDeadline + '\'' +
                ", state='" + state + '\'' +
                ", creationDate='" + creationDate + '\'' +
                ", institution=" + institution +
                ", volunteer=" + volunteer +
                '}';
    }
}
