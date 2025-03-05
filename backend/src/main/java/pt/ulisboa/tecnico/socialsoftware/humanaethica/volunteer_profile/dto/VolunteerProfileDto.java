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
        this.shortBio = shortBio;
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

    private List<ParticipationDto> getSelectedParticipations() {
        return this.selectedParticipations;
    }

    private void setSelectedParticipations(List<ParticipationDto> participations) {
        this.selectedParticipations = participations;
    }
}