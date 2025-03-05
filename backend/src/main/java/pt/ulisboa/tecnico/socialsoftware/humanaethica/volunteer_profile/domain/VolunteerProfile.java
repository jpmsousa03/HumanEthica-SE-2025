package pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteer_profile.domain;

import java.util.ArrayList;
import java.util.List;
import static java.lang.Math.min;
import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.*;

import jakarta.persistence.*;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.domain.Participation;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.volunteer_profile.dto.VolunteerProfileDto; 

@Entity
@Table(name = "volunteer_profile")
public class VolunteerProfile {
    
    private static final int SHORT_BIO_MIN_LENGHT = 10;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne
    @JoinColumn(name = "volunteer_id", referencedColumnName = "id")
    private Volunteer volunteer;

    @OneToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "volunteer_profile_participations")
    private List<Participation> selectedParticipations = new ArrayList<>();

    private String shortBio;
    private int numTotalEnrollments;
    private int numTotalParticipations;
    private int numTotalAssesments;
    private double averageRating;

    public VolunteerProfile() {
    }

    public VolunteerProfile(Volunteer volunteer, VolunteerProfileDto volunteerProfileDto) {
        setShortBio(volunteerProfileDto.getShortBio());
        this.numTotalEnrollments = volunteerProfileDto.getEnrollments();
        this.numTotalParticipations = volunteerProfileDto.getParticipations();
        this.numTotalAssesments = volunteerProfileDto.getAssesments();
        this.averageRating = volunteerProfileDto.getAverageRating();
        this.id = null;
        setSelectedParticipations(volunteerProfileDto.getSelectedParticipations());
        
    }


    public int getId() {
        return this.id;
    }

    public void setVolunteer(Volunteer volunteer) {
        this.volunteer = volunteer;
        volunteer.setProfile(this);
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
        this.selectedParticipations = selectedParticipations;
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

    public int getAssesments() {
        return this.numTotalAssesments;
    }

    public double getAverageRating() {
        return this.averageRating;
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


    /* Add/Remove selected participation */

    public void addParticipation(Participation participation) {
        if (participation.getVolunteer() != this.volunteer) {
            throw new HEException(PARTICIPATIONS_NOT_FROM_VOLUNTEER, this.getId());
        }
        if (participation.getVolunteerReview() == null) {
            throw new HEException(ALL_SELECTED_PARTICIPATIONS_MUST_BE_REVIEWED);
        }
        this.selectedParticipations.add(participation);
    }

    public void removeParticipation(Participation participation) {
        try {
            this.selectedParticipations.remove(participation);
            enoughSelectedParticipations();

        } catch (HEException e){

            addParticipation(participation);
        }
    }


    /* Verify invariants */
    
    public void verifyInvariants() {
        shortBioLongerThanTenCharacters();
        participationsAreReviewed();
        enoughSelectedParticipations();
        participationsAreFromVolunteer();
    }


    public void shortBioLongerThanTenCharacters() {
        if (this.shortBio == null || this.shortBio.length() < SHORT_BIO_MIN_LENGHT) {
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
        for (Participation participation : this.volunteer.getParticipations()) {
            if (participation.getVolunteerReview() != null) {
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
        for (Participation participation : this.getSelectedParticipations()) {
            if (participation.getVolunteer().getId() != this.id) {
                throw new HEException(PARTICIPATIONS_NOT_FROM_VOLUNTEER, this.volunteer.getId());
            }
        }
    }
}

    