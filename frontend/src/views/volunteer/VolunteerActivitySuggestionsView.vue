<template>
  <v-card class="table">
    <v-data-table
      :headers="headers"
      :items="activitySuggestions"
      :search="search"
      disable-pagination
      :hide-default-footer="true"
      :mobile-breakpoint="0"
      data-cy="volunteerActivitySuggestionsTable"
    > 
      <template v-slot:top>
        <v-card-title>
          <v-text-field
            v-model="search"
            append-icon="search"
            label="Search"
            class="mx-2"
          />
          <v-spacer />
          <v-btn color="primary" dark @click="newActivitySuggestion" data-cy="newActivitySuggestion"
            >New Activity Suggestion</v-btn
          >
        </v-card-title>
      </template>
    </v-data-table>
    <activity-suggetion-dialog
      v-if="currentActivitySuggestion && editActivitySuggestionDialog"
      v-model="editActivitySuggestionDialog"
      :activity-suggestion="currentActivitySuggestion"
      :institutions="institutions"
      v-on:close-activity-suggestion-dialog="onCloseActivitySuggestionDialog"
      v-on:save-activity-suggestion="onSaveActivitySuggestion"
    />
  </v-card>
</template>

<script lang="ts">
import { Component, Vue } from 'vue-property-decorator';
import { show } from 'cli-cursor';
import RemoteServices from '@/services/RemoteServices';
import Institution from '@/models/institution/Institution';
import ActivitySuggestion from '@/models/activity/ActivitySuggestion';
import ActivitySuggestionDialog from '@/views/volunteer/ActivitySuggestionDialog.vue';

@Component({
  components: {
    "activity-suggetion-dialog": ActivitySuggestionDialog,
  },
  methods: { show },
})
export default class VolunteerActivitySuggestionsView extends Vue {
  activitySuggestions: ActivitySuggestion[] = []; // TODO: this is the object that will be used to fill in the table
  institutions: Institution[] = [];
  search: string = '';
  currentActivitySuggestion: ActivitySuggestion | null = null;
  editActivitySuggestionDialog: boolean = false;
  suspendActivitySuggestionDialog: boolean = false;


  headers: object = [
    {
      text: 'Name',
      value: 'name',
      align: 'left',
      width: '10%',
    },  
    {
      text: 'Institution',
      value: 'institution.name',
      align: 'left',
      width: '10%',
    },
    {
      text: 'Description',
      value: 'description',
      align: 'left',
      width: '30%',
    },
    {
      text: 'Region',
      value: 'region',
      align: 'left',
      width: '5%',
    },
    {
      text: 'Participants Limit',
      value: 'participantsNumberLimit',
      align: 'left',
      width: '5%',
    },
    {
      text: 'Start Date',
      value: 'formattedStartingDate',
      align: 'left',
      width: '5%',
    },
    {
      text: 'End Date',
      value: 'formattedEndingDate',
      align: 'left',
      width: '5%',
    },
    {
      text: 'Application Deadline',
      value: 'formattedApplicationDeadline',
      align: 'left',
      width: '5%',
    },
    {
      text: 'Creation Date',
      value: 'creationDate',
      align: 'left',
      width: '5%',
    },
    {
      text: 'State',
      value: 'state',
      align: 'left',
      width: '5%',
    },
  ];

  async created() {
    await this.$store.dispatch('loading');
    try {
      let userId = this.$store.getters.getUser.id;
      this.activitySuggestions = await RemoteServices.getActivitySuggestionsbyVolunteer(userId);
      this.institutions = await RemoteServices.getInstitutions();
      this.activitySuggestions.forEach(suggestion => {
        const foundInstitution = this.institutions.find(i => i.id === suggestion.institutionId);
        if (foundInstitution !== undefined) {
          suggestion.institution = foundInstitution;
        } 
      });
      console.log('Activity Suggestions:', this.activitySuggestions);
      console.log('Institutions:', this.institutions);
    } catch (error) {
      await this.$store.dispatch('error', error);
    }
    await this.$store.dispatch('clearLoading');
  }

  newActivitySuggestion(){
  this.currentActivitySuggestion = new ActivitySuggestion();
  this.editActivitySuggestionDialog = true;
  }

  onCloseActivitySuggestionDialog() {
    this.currentActivitySuggestion = null;
    this.editActivitySuggestionDialog = false;
  }

  onSaveActivitySuggestion(activitySuggestion: ActivitySuggestion) {
    if (activitySuggestion.institutionId) {
      const institution = this.institutions.find(i => i.id === activitySuggestion.institutionId);
      if (institution) {
        activitySuggestion.institution = institution;
      }
    }
    this.activitySuggestions.push(activitySuggestion);
    this.currentActivitySuggestion = null;
    this.editActivitySuggestionDialog = false;
  }

}
</script>

<style lang="scss" scoped>
.date-fields-container {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.date-fields-row {
  display: flex;
  gap: 16px;
  margin-top: 8px;
}
</style>