package pt.ulisboa.tecnico.socialsoftware.humanaethica.user.dto;

import static org.junit.jupiter.api.DynamicTest.stream;

import java.util.List;

import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.domain.Participation;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.VolunteerProfile;

public class VolunteerProfileDto {
    private int id;
    private int numTotalParticipations;
    private int numTotalAssessments;
    private int numTotalEnrollments;
    private double averageRating;
    private String shortBio;
    private List<Participation> selectedParticipations;

    public VolunteerProfileDto() {}

    public VolunteerProfileDto(VolunteerProfile profile) {
        this.id = profile.getId();
        this.shortBio = profile.getShortBio();
        this.numTotalParticipations = profile.getParticipations();
        this.numTotalAssessments = profile.getAssessments();
        this.numTotalEnrollments = profile.getEnrollments();
        this.averageRating = profile.getAverageRating();
        this.selectedParticipations = profile.getSelectedParticipations();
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

    public List<Participation> getSelectedParticipations() {
        return this.selectedParticipations;
    }

    public void setSelectedParticipations(List<Participation> participations) {
        this.selectedParticipations = participations;
    }
}