package pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain;

import java.util.ArrayList;
import java.util.List;
import static java.lang.Math.min;
import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.*;

import jakarta.persistence.*;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.domain.Participation;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.dto.VolunteerProfileDto;

@Entity
@Table(name = "volunteer_profile")
public class VolunteerProfile {
    
    private static final int SHORT_BIO_MIN_LENGHT = 10;
    
    @Id
    private Integer id;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "volunteer_id", referencedColumnName = "id")
    private Volunteer volunteer;

    @OneToMany(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
    private List<Participation> selectedParticipations = new ArrayList<>();

    private String shortBio;
    private int numTotalEnrollments;
    private int numTotalParticipations;
    private int numTotalAssessments;
    private double averageRating;

    public VolunteerProfile() {
    }

    public VolunteerProfile(Volunteer volunteer, VolunteerProfileDto volunteerProfileDto) {
        setId(volunteer.getId());
        setShortBio(volunteerProfileDto.getShortBio());
        setVolunteer(volunteer);
        updateParticipations();
        updateEnrollments();
        updateAssessments();

        setSelectedParticipations(volunteerProfileDto.getSelectedParticipations());

        shortBioLongerThanTenCharacters();
        setProfile();
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public int getId() {
        return this.id;
    }

    public void setVolunteer(Volunteer volunteer) {
        this.volunteer = volunteer;
    }

    public void setProfile() {
        this.volunteer.setProfile(this);
    }

    public Volunteer getVolunteer() {
        return this.volunteer;
    }

    public void setShortBio(String shortBio) {
        this.shortBio = shortBio;
    }

    public String getShortBio() {
        return this.shortBio;
    }

    public void setSelectedParticipations(List<Participation> selectedParticipations) {
        if (selectedParticipations != null) {
            for (Participation participation : selectedParticipations)
                this.selectedParticipations.add(participation);
        }
        participations_invariants();
    }

    public void addSelectedParticipation(Participation participation) {
        this.selectedParticipations.add(participation);
        participations_invariants();
    }

    public List<Participation> getSelectedParticipations() {
        return this.selectedParticipations;
    }

    public int getEnrollments() {
        return this.numTotalEnrollments;
    }

    public int getParticipations() {
        return this.numTotalParticipations;
    }

    public int getAssessments() {
        return this.numTotalAssessments;
    }

    public double getAverageRating() {
        return this.averageRating;
    }

    /* Update values after changes in Enrollments, Participations and Assessments by the Volunteer */

    public void updateEnrollments() {
        if (this.volunteer.getEnrollments() == null) {
            this.numTotalEnrollments = 0;
            return;
        }
        this.numTotalEnrollments = this.volunteer.getEnrollments().size();
    }

    public void updateParticipations() {
        if(this.volunteer.getParticipations() == null) {
            this.numTotalParticipations = 0;
            this.averageRating = 0;
            return;
        }

        this.numTotalParticipations = this.volunteer.getParticipations().size();
        double new_avg = 0;
        int numReviewedParticipations = 0;

        for(int i = 0; i < this.numTotalParticipations; i++) {
            if (this.volunteer.getParticipations().get(i).getVolunteerRating() != null) {
                new_avg += this.volunteer.getParticipations().get(i).getVolunteerRating();
                numReviewedParticipations++;
            }
        }

        this.averageRating = new_avg/numReviewedParticipations;
    }

    public void updateAssessments() {
        if (this.volunteer.getAssessments() == null) {
            this.numTotalAssessments = 0;
            return;
        }
        this.numTotalAssessments = this.volunteer.getAssessments().size();
    }

    /* Verify invariants */
    public void shortBioLongerThanTenCharacters() {
        if (this.shortBio == null || this.shortBio.length() < SHORT_BIO_MIN_LENGHT) {
            throw new HEException(SHORT_BIO_SHOULD_BE_AT_LEAST_TEN_CHARACTERS_LONG);
        }
    }


    public void participations_invariants() {
        if (this.selectedParticipations == null) {
            enoughSelectedParticipations();
            return;
        }
        participationsAreFromVolunteer();
        participationsAreReviewed();
        enoughSelectedParticipations();
    }

    public void participationsAreReviewed() {
        for (Participation participation : this.selectedParticipations) {
            if (participation.getMemberReview() == null) {
                throw new HEException(ALL_SELECTED_PARTICIPATIONS_MUST_BE_REVIEWED);
            }
        }
    }

    public void enoughSelectedParticipations() {
        int reviewedParticipations = 0;
        if (this.volunteer.getParticipations() == null || this.selectedParticipations == null)
            return;
        for (Participation participation : this.volunteer.getParticipations()) {
            if (participation.getMemberReview() != null) {
                reviewedParticipations++;
            }
        }

        int minParticipations = min(this.getParticipations(), reviewedParticipations);

        if (this.selectedParticipations == null || 
            this.selectedParticipations.size() < minParticipations) {
                throw new HEException(NOT_ENOUGH_SELECTED_PARTICIPATIONS, minParticipations+1);
        }
    }

    public void participationsAreFromVolunteer() {
        for (Participation participation : this.selectedParticipations) {
            if (participation.getVolunteer().getId() != this.id) {
                throw new HEException(PARTICIPATIONS_NOT_FROM_VOLUNTEER, this.volunteer.getId());
            }
        }
    }
}

    