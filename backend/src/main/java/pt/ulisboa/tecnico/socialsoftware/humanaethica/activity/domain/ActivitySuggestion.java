package pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain;

import jakarta.persistence.*;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.dto.ActivityDto;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.domain.Institution;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.domain.Volunteer;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.*;



@Entity
@Table(name = "activity_sugg")
public class Activity_Suggestion {
    private static final int MIN_DESCRIPTION_SIZE = 10;

    public enum State {REJECTED, APPROVED, IN_REVIEW}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    private String region;
    private String description;
    private Integer participantsNumberLimit;
    private LocalDateTime startingDate;
    private LocalDateTime endingDate;
    private LocalDateTime applicationDeadline;

    @ManyToOne
    private Institution institution;

    @ManyToOne
    private Volunteer volunteer;   

    @Enumerated(EnumType.STRING)
    private Activity_Suggestion.State state = Activity_Suggestion.State.IN_REVIEW;

    @Column(name = "creation_date")
    private LocalDateTime creationDate;

    public Activity_Suggestion() {
    }

   public ActivitySuggestion(Institution institution, Volunteer volunteer, ActivitySuggestionDto activitySuggestionDto) {
        setInstitution(institution);
        setVolunteer(volunteer);
        setRegion(activityDto.getRegion());
        setParticipantsNumberLimit(activityDto.getParticipantsNumberLimit());
        setDescription(activityDto.getDescription());
        setCreationDate(DateHandler.now());
        setStartingDate(DateHandler.toLocalDateTime(activityDto.getStartingDate()));
        setEndingDate(DateHandler.toLocalDateTime(activityDto.getEndingDate()));
        setApplicationDeadline(DateHandler.toLocalDateTime(activityDto.getApplicationDeadline()));
        verifyInvariants();
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
       this.name = name;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public Integer getParticipantsNumberLimit() {
        return participantsNumberLimit;
    }

    public void setParticipantsNumberLimit(Integer participantsNumberLimit) {
        this.participantsNumberLimit = participantsNumberLimit;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getStartingDate() {
        return startingDate;
    }

    public void setStartingDate(LocalDateTime startingDate) {
        this.startingDate = startingDate;
    }

    public LocalDateTime getEndingDate() {
        return endingDate;
    }

    public void setEndingDate(LocalDateTime endingDate) {
        this.endingDate = endingDate;
    }

    public LocalDateTime getApplicationDeadline() {
        return applicationDeadline;
    }

    public void setApplicationDeadline(LocalDateTime applicationDeadline) {
        this.applicationDeadline = applicationDeadline;
    }

    public Activity.State getState() {
        return state;
    }

    public void setState(Activity.State state) {
        this.state = state;
    }

    public void validate() {
        setState(Activity.State.APPROVED);
    }

    public void reject() {
        setState(Activity.State.REJECTED);
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public void setInstitution(Institution institution) {
        this.institution = institution;
        institution.addActivity(this);
    }

    public Institution getInstitution() {
        return institution;
    }

    public void setVolunteer(Volunteer volunteer) {
        this.volunteer = volunteer;
        volunteer.addSuggestedActivity
    }

    public Volunteer getVolunteer() {
        return volunteer;
    }

    private void verifyInvariants() {
        descriptionAdequateLength();
        nameIsUnique();
        applicationDeadlineAdequate();
    }

    private void descriptionAdequateLength() {

        if (this.description == null) {
            throw new HEException(ACTIVITY_SUGGESTION_DESCRIPTION_INVALID);
        }

        var textSize = this.description.length();
        if (textSize < MIN_DESCRIPTION_SIZE) {
            throw new HEException(ACTIVITY_SUGGESTION_DESCRIPTION_INVALID);
        }
    }


    private void applicationDeadlineAdequate() {
        if (this.applicationDeadline.isBefore(this.creationDate.plusDays(7))) {
            throw new HEException(ACTIVITY_SUGGESTION_APPLICATION_DEADLINE_INVALID);
        }
    }


    private void nameIsUnique() {
        if (this.member.getSuggestedActivities().stream()
                .anyMatch(activity -> activity != this && activity.getName().equals(this.getName()))) {
            throw new HEException(ACTIVITY_SUGGESTION_ALREADY_EXISTS);
        }
    }

}
