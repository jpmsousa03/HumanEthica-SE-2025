package pt.ulisboa.tecnico.socialsoftware.humanaethica.user.dto;

import static org.junit.jupiter.api.DynamicTest.stream;

import java.util.List;
import java.util.ArrayList;

import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.domain.Participation;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.dto.ParticipationDto;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.VolunteerProfile;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User.Role;

public class VolunteerProfileDto {
    private int id;
    private int numTotalParticipations;
    private int numTotalAssessments;
    private int numTotalEnrollments;
    private double averageRating;
    private String shortBio;
    private List<ParticipationDto> selectedParticipations;

    public VolunteerProfileDto() {}

    public VolunteerProfileDto(VolunteerProfile profile) {
        this.id = profile.getId();
        this.shortBio = profile.getShortBio();
        this.numTotalParticipations = profile.getNumTotalParticipations();
        this.numTotalAssessments = profile.getNumTotalAssessments();
        this.numTotalEnrollments = profile.getNumTotalEnrollments();
        this.averageRating = profile.getAverageRating();
        this.selectedParticipations = new ArrayList<>();

        for(Participation participation : profile.getSelectedParticipations()) {
            this.selectedParticipations.add(new ParticipationDto(participation, Role.VOLUNTEER));
        }
    }

    public void setId(Integer id) {this.id = id;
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

    public int getNumTotalParticipations() {
        return numTotalParticipations;
    }

    public void setNumTotalParticipations(int numTotalParticipations) {
        this.numTotalParticipations = numTotalParticipations;
    }

    public int getNumTotalAssessments() {
        return numTotalAssessments;
    }

    public void setNumTotalAssessments(int numTotalAssessments) {
        this.numTotalAssessments = numTotalAssessments;
    }

    public int getNumTotalEnrollments() {
        return numTotalEnrollments;
    }

    public void setNumTotalEnrollments(int numTotalEnrollments) {
        this.numTotalEnrollments = numTotalEnrollments;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public List<ParticipationDto> getSelectedParticipations() {
        return this.selectedParticipations;
    }

    public void setSelectedParticipations(List<ParticipationDto> participations) {
        this.selectedParticipations = participations;
    }
}