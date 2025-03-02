package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteer_profile.domain;

import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.ACTIVITY_INVALID_DATE;
import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.ALL_SELECTED_PARTICIPATIONS_MUST_BE_REVIEWED;
import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.NOT_ENOUGH_SELECTED_PARTICIPATIONS;
import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.SHORT_BIO_SHOULD_BE_AT_LEAST_TEN_CHARACTERS_LONG;

import java.util.ArrayList;
import java.util.List;
import static java.lang.Math.min;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.domain.Participation;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer;

@Entity
@Table(name = "volunteer_profile")
public class VolunteerProfile {
    
    @ID
    final Integer id;

    @OneToOne
    final Volunteer volunteer;

    @OneToMany
    private List<Participation> selectedParticipations = new ArrayList<>();

    private String shortBio;
    private int numTotalEnrollments;
    private int numTotalParticipations;
    private int numTotalAssesments;
    private double averageRating;

    VolunteerProfile(String shortBio, Volunteer volunteer, List<Participation> selectedParticipations) {

        this.volunteer = volunteer;
        this.shortBio = shortBio;
        this.id = volunteer.getId();

        updateAssesments();
        updateEnrollments();
        updateParticipations();
        setSelectedParticipations(selectedParticipations);

        // verify invariants
        shortBioLongerThanTenCharacters();
        participationsAreReviewed();
        participationsAreFromVolunteer();
        enoughSelectedParticipations();
    }

    /* Get methods */

    public Volunteer getVolunteer() {
        return volunteer;
    }

    public String getShortBio() {
        return shortBio;
    }

    public int getTotalEnrollments() {
        return numTotalEnrollments;
    }

    public int getTotalParticipations() {
        return numTotalParticipations;
    }

    public int getTotalAssesments() {
        return numTotalAssesments;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public List<Participation> getSelectedParticipations() {
        return this.selectedParticipations;
    }

    public setSelectedParticipations(List<Participation> selectedParticipations) {
        this.selectedParticipations = selectedParticipations;
    }

    /* Update values after changes in Enrollments, Participations and Assesments by the Volunteer */

    public void updateEnrollments() {
        this.numTotalEnrollments = this.volunteer.getEnrollments().size();
    }

    public void updateParticipations() {
        this.numTotalEnrollments = this.volunteer.getParticipations().size();
        
        double new_avg = 0;

        for(int i = 0; i < this.numTotalParticipations; i++) {
            new_avg += this.volunteer.getParticipations().get(i).getVolunteerRating();
        }

        this.averageRating = new_avg/this.numTotalParticipations;
    }

    public void updateAssesments() {
        this.numTotalEnrollments = this.volunteer.getAssessments().size();
    }

    /* Pinned Participations methods */

    // Participation must be from this volunteer
    public void showParticipation(Participation participation) {
        if (participation.getVolunteer() != this.volunteer) {
            throw HEException(PARTICIPATIONS_NOT_FROM_VOLUNTEER, this.volunteer.getId())
        }
        this.participations.add(participation);
    }

    // Participation must be in list
    public void unshowParticipation(Participation participation) {
        try {
            this.participations.remove(participation);
            enoughSelectedParticipations();

        } catch (HEException e){

            showParticipation(participation);
        }
        
    }


// Domain Test:
// Create objects and check invariants (mocks)

// Service Test:
// Database

//git push -u origin volunteer_profile

// verify invariants

        // INVARIANTS:
        // - shortBio must be at least 10 character long
        // - all selected participations must be reviewed/evaluated
        // - participation number must be at least ns >= min(total_participations/2, total reviewed participations)

    public void shortBioLongerThanTenCharacters() {
        if (this.shortBio == null || this.shortBio.length() < 10) {
            throw new HEException(SHORT_BIO_SHOULD_BE_AT_LEAST_TEN_CHARACTERS_LONG);
        }
    }

    public void participationsAreReviewed() {
        for (Participation participation : this.selectedParticipations) {
            if (participation.getVolunteerReview() == null) {
                throw new HEException(ALL_SELECTED_PARTICIPATIONS_MUST_BE_REVIEWED);
            }
        }
    }

    public void enoughSelectedParticipations() {
        int reviewedParticipations = 0;
        for (Participation participation : this.volunteer.getSelectedParticipations()) {
            if (participation.getVolunteerReview() != null) {
                reviewedParticipations++;
            }
        }

        int minParticipations = min(this.getTotalParticipations(), reviewedParticipations);

        if (this.selectedParticipations == null || 
            this.selectedParticipations.size() < minParticipations) {
                throw new HEException(NOT_ENOUGH_SELECTED_PARTICIPATIONS, minParticipations+1);
        }
    }

    public void participationsAreFromVolunteer() {
        for (Participation participation : this.volunteer.getSelectedParticipations()) {
            if (participation.getVolunteer().getId() != this.ID) {
                throw new HEException(PARTICIPATIONS_NOT_FROM_VOLUNTEER, this.volunteer.getId());
            }
        }
    }

}