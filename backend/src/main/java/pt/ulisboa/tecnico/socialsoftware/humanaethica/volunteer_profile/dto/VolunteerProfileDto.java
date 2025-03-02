public class VolunteerProfileDto {

    private Volunteer volunteer;

    private String shortBio;

    private int numTotalEnrollments;

    private int numTotalParticipations;
    
    private int numTotalAssesments;
    
    private double averageRating;

    private List<Participation> selectedParticipations;

    public VolunteerProfileDto(VolunteerProfile profile) {
        this.volunteer = profile.getVolunteer();
        this.shortBio = profile.getShortBio();
        this.numTotalEnrollments = profile.getEnrollments();
        this.numTotalParticipations = profile.getParticipations();
        this.numTotalAssesments = profile.getAssessments();
        this.averageRating = profile.getAverageRating();
        this.selectedParticipations = profile.getSelectedParticipations();
    }

    public Volunteer getVolunteer() {
        return this.volunteer;
    }

    private String getShortBio() {
        return this.shortBio;
    }

    private void setShortBio(String shortBio) {
        this.shortBio = shortBio
    }

    private String getEnrollments() {
        return this.numTotalEnrollments;
    }

    private String getParticipations() {
        return this.numTotalParticipations;
    }

    private String getAssessments() {
        return this.numTotalAssesments;
    }

    private String getAverageRating() {
        return this.averageRating;
    }

    private getSelectedParticipations() {
        return this.selectedParticipations;
    }

    private void setSelectedParticipations(List<Participation> participations) {
        this.selectedParticipations = participations;
    }
}