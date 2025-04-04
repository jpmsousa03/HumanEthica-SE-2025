<template>
  <v-card class="table">
    <v-data-table
      :headers="headers"
      :items="activitySuggestions"
      :search="search"
      disable-pagination
      :hide-default-footer="true"
      :mobile-breakpoint="0"
      :key="activitySuggestions.length"
      data-cy="memberActivitySuggestionsTable"
    >
    <template v-slot:item.action="{ item }">
    <v-tooltip bottom>
      <template v-slot:activator="{ on }">
        <v-icon
          v-show="item.state !== 'APPROVED'"
          class="mr-2 action-button"
          v-on="on"
          @click="updateActivitySuggestionStatus(item, 'APPROVED')"
          color="green"
          data-cy="approveActivitySuggestionButton"
        >
          check_circle
        </v-icon>
      </template>
      <span>Approve Activity Suggestion</span>
    </v-tooltip>
    <v-tooltip bottom>
      <template v-slot:activator="{ on }">
        <v-icon
          v-show="item.state !== 'REJECTED'"
          class="mr-2 action-button"
          v-on="on"
          @click="updateActivitySuggestionStatus(item, 'REJECTED')"
          color="red"
          data-cy="rejectActivitySuggestionButton"
        >
          cancel
        </v-icon>
      </template>
      <span>Reject Activity Suggestion</span>
    </v-tooltip>
  </template>
      <template v-slot:item.institutionName="{ item }">
        {{ institutionName() }}
      </template>
      <template v-slot:top>
        <v-card-title>
          <v-text-field
            v-model="search"
            append-icon="search"
            label="Search"
            class="mx-2"
          />
        </v-card-title>
      </template>
    </v-data-table>
  </v-card>
</template>

<script lang="ts">
import { Component, Vue } from 'vue-property-decorator';
import Institution from '@/models/institution/Institution';
import RemoteServices from '@/services/RemoteServices';
import ActivitySuggestion from '@/models/activity/ActivitySuggestion';

@Component({
  components: {
  },
})
export default class VolunteerActivitySuggestionsView extends Vue {
  activitySuggestions: ActivitySuggestion[] = [];
  institution: Institution = new Institution();
  search: string = '';
  headers: object = [
    {
      text: 'Name',
      value: 'name',
      align: 'left',
      width: '10%',
    },
    {
      text: 'Institution',
      value: 'institutionName',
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
    {
      text: 'Actions',
      value: 'action',
      align: 'left',
      sortable: false,
      width: '5%',
    }
  ];

  async created() {
    await this.$store.dispatch('loading');
    try {
      let userId = this.$store.getters.getUser.id;
      this.institution = await RemoteServices.getInstitution(userId);
      if (this.institution.id !== null) {
        this.activitySuggestions = await RemoteServices.getActivitySuggestionsbyInstitution(this.institution.id);
      }
    } catch (error) {
      await this.$store.dispatch('error', error);
    }
    await this.$store.dispatch('clearLoading');
  }

  institutionName() {
    return this.institution.name;
  }

  async updateActivitySuggestionStatus(item: ActivitySuggestion, status: string) {
  try {
    if (item.id === null) {
      throw new Error('Activity Suggestion ID is required');
    }
    await RemoteServices.updateActivitySuggestionStatus(item.id, status);

    const index = this.activitySuggestions.findIndex(a => a.id === item.id);
    if (index !== -1) {
      this.$set(this.activitySuggestions[index], 'state', status); 
      this.activitySuggestions = [...this.activitySuggestions];
    }
  } catch (error) {
    await this.$store.dispatch('error', error);
  }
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