import User from '../user/User';
import Participation from '../participation/Participation';

export default class VolunteerProfile {
  id: number | null = null;
  shortBio: string = '';
  numTotalEnrollments: number = 0;
  numTotalParticipations: number = 0;
  numTotalAssessments: number = 0;
  averageRating: number = 0;
  volunteer: User | null = null;
  selectedParticipations: Participation[] = [];

  constructor(jsonObj?: VolunteerProfile) {
    if (jsonObj) {
      this.id = jsonObj.id;
      this.shortBio = jsonObj.shortBio;
      this.numTotalEnrollments = jsonObj.numTotalEnrollments;
      this.numTotalParticipations = jsonObj.numTotalParticipations;
      this.numTotalAssessments = jsonObj.numTotalAssessments;
      this.averageRating = jsonObj.averageRating;
      this.volunteer = jsonObj.volunteer ? new User(jsonObj.volunteer) : null;
      this.selectedParticipations = jsonObj.selectedParticipations
        ? jsonObj.selectedParticipations.map(
            (participation: any) => new Participation(participation),
          )
        : [];
    }
  }
}
