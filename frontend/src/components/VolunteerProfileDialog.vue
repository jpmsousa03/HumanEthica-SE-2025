<template>
  <v-dialog v-model="dialogVisible" persistent max-width="1300">
    <v-card>
      <v-card-title>
        <span class="headline">Create Volunteer Profile</span>
      </v-card-title>

      <v-card-text>
        <v-form ref="form" lazy-validation>
          <!-- Short Bio Field-->
          <v-text-field
            v-model="shortBio"
            label="Short Bio"
            placeholder="Enter your short bio"
            required
            :rules="[(v) => !!v || 'Short Bio is required.']"
            data-cy="createShortBioField"
          />

          <!-- Participations Table -->
          <div>
            <h3 class="mb-2">Selected Participations</h3>
            <v-data-table
              v-model="selectedParticipations"
              :items="participations"
              :headers="headers"
              :search="search"
              item-key="id"
              show-select
              :hide-default-footer="true"
              :mobile-breakpoint="0"
              @toggle-select-all="toggleSelectAll"
              data-cy="participations-table"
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
                  <!-- Header searchbar -->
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
          </div>
        </v-form>
      </v-card-text>

      <v-card-actions>
        <v-spacer></v-spacer>
        <v-btn color="secondary" variant="text" @click="$emit('close-dialog')">
          Close
        </v-btn>
        <v-btn
          color="primary"
          variant="text"
          @click="onSubmit"
          :disabled="!canSubmit"
          data-cy="createVolunteerSubmitButton"
        >
          Create Volunteer Profile
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>

<script lang="ts">
import { Vue, Component, Prop, Model } from 'vue-property-decorator';
import Participation from '@/models/participation/Participation';
import Activity from '@/models/activity/Activity';
import VolunteerProfile from '@/models/volunteer/VolunteerProfile';

@Component
export default class VolunteerProfileDialog extends Vue {
  @Model('dialogVisible', Boolean) dialogVisible!: boolean;
  @Prop({ type: Array, required: true })
  readonly participations!: Participation[];
  @Prop({ type: Array, required: true }) readonly activities!: Activity[];

  shortBio: string = '';
  selectedParticipations: Participation[] = [];
  selectAll: boolean = false;

  search: string = '';
  headers: object = [
    {
      text: '',
      value: 'checkbox',
      width: '5%',
    },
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
      width: '10%',
    },
    {
      text: 'Review',
      value: 'memberReview',
      align: 'left',
      width: '30%',
    },
    {
      text: 'Acceptance Date',
      value: 'acceptanceDate',
      align: 'left',
      width: '10%',
    },
  ];

  get someSelected() {
    return this.selectedParticipations.length > 0;
  }

  get isSelectAllChecked() {
    return this.participations.every((participation) =>
      this.selectedParticipations.includes(participation),
    );
  }

  get canSubmit() {
    return this.shortBio.trim() !== '';
  }

  onSubmit() {
    const volunteerProfile = new VolunteerProfile();
    volunteerProfile.shortBio = this.shortBio;
    volunteerProfile.selectedParticipations = this.selectedParticipations.map(
      (participation) => ({ ...participation }),
    );

    this.$emit('on-submit', volunteerProfile);
  }

  toggleSelectAll({ value }: { value: boolean }) {
    if (this.someSelected) {
      this.selectedParticipations = []; // Deselect all
    } else {
      this.selectedParticipations = [...this.participations]; // Select all
    }
  }

  activityName(participation: Participation) {
    return (
      this.activities.find(
        (activity) => activity.id === participation.activityId,
      )?.name || 'N/A'
    );
  }

  institutionName(participation: Participation) {
    return (
      this.activities.find(
        (activity) => activity.id === participation.activityId,
      )?.institution.name || 'N/A'
    );
  }

  getMemberRating(participation: Participation) {
    if (!participation || participation.memberRating == null) {
      return '';
    }
    return this.convertToStars(participation.memberRating);
  }

  convertToStars(rating: number) {
    const fullStars = '★'.repeat(Math.floor(rating));
    const emptyStars = '☆'.repeat(Math.floor(5 - rating));
    return `${fullStars}${emptyStars} ${rating}/5`;
  }
}
</script>
