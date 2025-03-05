package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteer_profile.dto;

import static org.junit.jupiter.api.DynamicTest.stream;

import java.util.List;
import java.util.stream.Collectors;

import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.domain.Participation;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.dto.ParticipationDto;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteer_profile.domain.VolunteerProfile;

public class VolunteerProfileDto {
    private int id;
    private String shortBio;
    private int numTotalEnrollments;
    private int numTotalParticipations;
    private int numTotalAssesments;
    private double averageRating;
    private List<Participation> selectedParticipations;

    public VolunteerProfileDto() {}

    public VolunteerProfileDto(VolunteerProfile profile) {
        this.id = profile.getId();
        this.shortBio = profile.getShortBio();
        this.numTotalEnrollments = profile.getEnrollments();
        this.numTotalParticipations = profile.getParticipations();
        this.numTotalAssesments = profile.getAssesments();
        this.averageRating = profile.getAverageRating();
        this.selectedParticipations = profile.getSelectedParticipations();
    }

    public int getId() {
        return this.id;
    }

    public String getShortBio() {
        return this.shortBio;
    }

    public void setShortBio(String shortBio) {
        this.shortBio = shortBio;
    }

    public int getEnrollments() {
        return this.numTotalEnrollments;
    }

    public int getParticipations() {
        return this.numTotalParticipations;
    }

    public int getAssesments() {
        return this.numTotalAssesments;
    }

    public double getAverageRating() {
        return this.averageRating;
    }

    public List<Participation> getSelectedParticipations() {
        return this.selectedParticipations;
    }

    public void setSelectedParticipations(List<Participation> participations) {
        this.selectedParticipations = participations;
    }
}