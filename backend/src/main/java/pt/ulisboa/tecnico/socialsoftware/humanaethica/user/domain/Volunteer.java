package pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain;

import jakarta.persistence.*;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.assessment.domain.Assessment;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.enrollment.domain.Enrollment;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.ActivitySuggestion;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.domain.Participation;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.report.domain.Report;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.VolunteerProfile;

import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue(User.UserTypes.VOLUNTEER)
public class Volunteer extends User {
    @OneToMany(mappedBy = "volunteer")
    private List<Enrollment> enrollments = new ArrayList<>();

    @OneToMany(mappedBy = "volunteer")
    private List<Participation> participations = new ArrayList<>();

    @OneToMany(mappedBy = "volunteer")
    private List<Assessment> assessments = new ArrayList<>();

    @OneToMany(mappedBy = "volunteer")
    private List<Report> reports = new ArrayList<>();

    @OneToOne(mappedBy = "volunteer", cascade = CascadeType.PERSIST, orphanRemoval = true)
    private VolunteerProfile profile;

    @OneToMany (cascade = CascadeType.ALL, mappedBy = "volunteer", orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ActivitySuggestion> suggestedActivities = new ArrayList<>();

    public Volunteer() {
    }

    public Volunteer(String name, String username, String email, AuthUser.Type type, State state) {
        super(name, username, email, Role.VOLUNTEER, type, state);
    }

    public Volunteer(String name, State state) {
        super(name, Role.VOLUNTEER, state);
    }

    // create volunteer profile
    public void setProfile(VolunteerProfile profile) {
        this.profile = profile;
    }

    public VolunteerProfile getProfile() {
        return this.profile;
    }

    public List<Enrollment> getEnrollments() {
        return enrollments;
    }

    public void setEnrollments(List<Enrollment> enrollments) {
        this.enrollments = enrollments;
        if(this.profile != null) this.profile.updateEnrollments();
    }

    public void addEnrollment(Enrollment enrollment) {
        this.enrollments.add(enrollment);
        if(this.profile != null) this.profile.updateEnrollments();
    }

    public void removeEnrollment(Enrollment enrollment) {
        this.enrollments.remove(enrollment);
        if(this.profile != null) this.profile.updateEnrollments();
    }

    public List<Participation> getParticipations() {
        return participations;
    }

    public void setParticipations(List<Participation> participations) {
        this.participations = participations;
        if(this.profile != null) this.profile.updateParticipations();
    }

    public void addParticipation(Participation participation) {
        this.participations.add(participation);
        if(this.profile != null) this.profile.updateParticipations();
    }

    public void deleteParticipation(Participation participation) {
        this.participations.remove(participation);
        if(this.profile != null) this.profile.updateParticipations();
    }

    public List<Assessment> getAssessments() {
        return this.assessments;
    }

    public void addAssessment(Assessment assessment) {
        this.assessments.add(assessment);
        if(this.profile != null) this.profile.updateAssessments();
    }

    public void deleteAssessment(Assessment assessment) {
        this.assessments.remove(assessment);
        if(this.profile != null) this.profile.updateAssessments();
    }

    public void addReport(Report report) {
        this.reports.add(report);
    }

    public void removeReport(Report report) {
        this.reports.remove(report);
    }

    public List<Report> getReports() {
        return reports;
    }

    public List<ActivitySuggestion> getSuggestedActivities() {
        return suggestedActivities;
    }

    public void addSuggestedActivity(ActivitySuggestion suggestedActivity) {
        this.suggestedActivities.add(suggestedActivity);
    }
}
