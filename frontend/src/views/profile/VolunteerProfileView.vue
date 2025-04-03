<template>
  <div class="container">
    <!-- Button for profile creation -->
    <div v-if="!profile && isVolunteer">
      <h1 class="mb-6">Volunteer Profile</h1>
      <h2 class="mb-2">
        No volunteer profile found. Click the button to create one!
      </h2>
      <v-btn
        @click="openDialog"
        color="primary"
        data-cy="createVolunteerDialogButton"
        >Create Volunteer Profile</v-btn
      >

      <!-- Use v-model to bind dialog visibility and pass handleSubmit as a prop -->
      <VolunteerProfileDialog
        v-if="dialogVisible"
        v-model="dialogVisible"
        :participations="participations"
        :activities="activities"
        v-on:on-submit="handleSubmit"
        v-on:close-dialog="closeDialog"
      />
    </div>

    <div v-if="profile">
      <h1>Volunteer: {{ profile.volunteer?.name }}.</h1>
      <div class="text-description">
        <p><strong>Short Bio:</strong> {{ profile.shortBio }}</p>
      </div>
      <div class="stats-container">
        <div class="items">
          <div ref="volunteerId" class="icon-wrapper">
            <span>{{ profile.numTotalEnrollments }}</span>
          </div>
          <div class="project-name">
            <p>Total Enrollments</p>
          </div>
        </div>
        <div class="items">
          <div ref="volunteerId" class="icon-wrapper">
            <span data-cy="num-total-participations">{{
              profile.numTotalParticipations
            }}</span>
          </div>
          <div class="project-name">
            <p>Total Participations</p>
          </div>
        </div>
        <div class="items">
          <div ref="volunteerId" class="icon-wrapper">
            <span>{{ profile.numTotalAssessments }}</span>
          </div>
          <div class="project-name">
            <p>Total Assessments</p>
          </div>
        </div>
      </div>

      <div class="stats-container">
        <div class="items">
          <div ref="volunteerId" class="icon-wrapper">
            <span>{{ profile.averageRating.toFixed(2) }}</span>
          </div>
          <div class="project-name">
            <p>Average Rating</p>
          </div>
        </div>
      </div>

      <div>
        <h2>Selected Participations</h2>
        <div>
          <v-card class="table">
            <v-data-table
              :items="profile.selectedParticipations"
              :headers="headers"
              :search="search"
              disable-pagination
              :hide-default-footer="true"
              :mobile-breakpoint="0"
              data-cy="volunteerSelectedParticipationsTable"
            >
              <template v-slot:item.activityName="{ item }">
                {{ activityName(item) }}
              </template>
              <template v-slot:item.institutionName="{ item }">
                {{ institutionName(item) }}
              </template>
              <template v-slot:item.memberRating="{ item }">
                {{ getMemberRating(item) }}
              </template>
              <template v-slot:top>
                <v-card-title>
                  <v-text-field
                    v-model="search"
                    append-icon="search"
                    label="Search"
                    class="mx-2"
                  />
                  <v-spacer />
                </v-card-title>
              </template>
            </v-data-table>
          </v-card>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import { Component, Vue } from 'vue-property-decorator';
import RemoteServices from '@/services/RemoteServices';
import Participation from '@/models/participation/Participation';
import VolunteerProfile from '@/models/volunteer/VolunteerProfile';
import VolunteerProfileDialog from '@/components/VolunteerProfileDialog.vue';
import Activity from '@/models/activity/Activity';

@Component({
  components: {
    VolunteerProfileDialog,
  },
})
export default class VolunteerProfileView extends Vue {
  userId: number = 0;
  profile: VolunteerProfile | null = null;
  participations: Participation[] = [];
  activities: Activity[] = [];
  dialogVisible: boolean = false;

  search: string = '';
  headers: object = [
    {
      text: 'Activity Name',
      value: 'activityName',
      align: 'left',
      width: '20%',
    },
    {
      text: 'Institution',
      value: 'institutionName',
      align: 'left',
      width: '20%',
    },
    {
      text: 'Rating',
      value: 'memberRating',
      align: 'left',
      width: '20%',
    },
    {
      text: 'Review',
      value: 'memberReview',
      align: 'left',
      width: '40%',
    },
  ];

  async created() {
    await this.$store.dispatch('loading');

    try {
      this.userId = Number(this.$route.params.id);
      this.participations = await RemoteServices.getVolunteerParticipations();
      this.activities = await RemoteServices.getActivities();

      // Check if profile exists
      const profile = await RemoteServices.getVolunteerProfile(this.userId);
      if (profile) this.profile = profile;
    } catch (error) {
      await this.$store.dispatch('error', error);
    }
    await this.$store.dispatch('clearLoading');
  }

  openDialog() {
    this.dialogVisible = true;
  }

  closeDialog() {
    this.dialogVisible = false;
  }

  async handleSubmit(profile: VolunteerProfile) {
    try {
      await this.$store.dispatch('loading');

      this.profile = await RemoteServices.createVolunteerProfile(profile);
      this.closeDialog();
    } catch (error) {
      await this.$store.dispatch('error', error);
    } finally {
      await this.$store.dispatch('clearLoading');
    }
  }

  activityName(participation: Participation) {
    return this.activities.find(
      (activity) => activity.id == participation.activityId,
    )?.name;
  }

  institutionName(participation: Participation) {
    let activity = this.activities.find(
      (activity) => activity.id == participation.activityId,
    );
    return activity?.institution.name;
  }

  getMemberRating(participation: Participation): string {
    if (!participation || participation.memberRating == null) {
      return '';
    }
    return this.convertToStars(participation.memberRating);
  }

  convertToStars(rating: number): string {
    const fullStars = '★'.repeat(Math.floor(rating));
    const emptyStars = '☆'.repeat(Math.floor(5 - rating));
    return `${fullStars}${emptyStars} ${rating}/5`;
  }

  get isVolunteer() {
    return this.$store.getters.isVolunteer;
  }
}
</script>

<style lang="scss" scoped>
.stats-container {
  display: flex;
  flex-direction: row;
  flex-wrap: wrap;
  justify-content: center;
  align-items: stretch;
  align-content: center;
  height: 100%;

  .items {
    background-color: rgba(255, 255, 255, 0.75);
    color: #696969;
    border-radius: 5px;
    flex-basis: 25%;
    margin: 20px;
    cursor: pointer;
    transition: all 0.6s;
  }
}

.icon-wrapper,
.project-name {
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon-wrapper {
  font-size: 100px;
  transform: translateY(0px);
  transition: all 0.6s;
}

.icon-wrapper {
  align-self: end;
}

.project-name {
  align-self: start;
}

.project-name p {
  font-size: 24px;
  font-weight: bold;
  letter-spacing: 2px;
  transform: translateY(0px);
  transition: all 0.5s;
}

.items:hover {
  border: 3px solid black;

  & .project-name p {
    transform: translateY(-10px);
  }

  & .icon-wrapper i {
    transform: translateY(5px);
  }
}

.text-description {
  display: block;
  padding: 1em;
}
</style>
