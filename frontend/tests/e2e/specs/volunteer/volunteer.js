describe('Volunteer', () => {
  beforeEach(() => {
    cy.deleteAllButArs();
    cy.createDemoEntities();
    cy.createDatabaseInfoForVolunteerProfile();
    cy.demoVolunteerLogin();
  });

  afterEach(() => {});

  it('creates a new volunteer profile and verifies details', () => {
    cy.get('[data-cy="profiles"]').click();

    // Intercept requests to backend
    cy.intercept('GET', '/participations/volunteer').as('getParticipations');
    cy.intercept('GET', '/activities').as('getActivities');
    cy.intercept('GET', '/profile/volunteer/*').as('getProfile');

    // Navigate to "My Profile" page
    cy.get('[data-cy="volunteer-profile"]').click();

    // Wait for data to load
    cy.wait('@getParticipations');
    cy.wait('@getActivities');
    cy.wait('@getProfile');

    // Open profile creation dialog
    cy.get('[data-cy="createVolunteerDialogButton"]').click();

    // Fill in short bio
    cy.get('[data-cy="createShortBioField"]').type(
      'This is a short bio for testing',
    );

    // Select two participations
    cy.get('[data-cy="participations-table"]')
      .find('.v-data-table__checkbox')
      .eq(1)
      .click();
    cy.get('[data-cy="participations-table"]')
      .find('.v-data-table__checkbox')
      .eq(2)
      .click();

    // Intercept create profile request before submitting
    cy.intercept('POST', '/profile/volunteer').as(
      'createVolunteerProfileRequest',
    );

    // Submit the profile
    cy.get('[data-cy="createVolunteerSubmitButton"]').click();
    cy.wait('@createVolunteerProfileRequest');

    // Check total participations count is shown
    cy.get('[data-cy="num-total-participations"]')
      .should('not.be.empty') // Check that it's not empty
      .invoke('text')
      .and((text) => {
        const numTotalParticipations = parseInt(text.trim(), 10);
        expect(numTotalParticipations).to.be.greaterThan(0); // Assert the number is greater than 0
      });

    // Verify at least one participation appears
    cy.get('[data-cy="volunteerSelectedParticipationsTable"] tbody tr').should(
      'have.length.greaterThan',
      0,
    );

    cy.logout();

    cy.visit('/');

    cy.get('[data-cy="profiles"]').click();

    // Intercept request to backend
    cy.intercept('GET', '/profile/volunteers').as('getProfiles');

    // Navigate to "My Profile" page
    cy.get('[data-cy="view-profiles"]').click();

    // Wait for data to load
    cy.wait('@getProfiles');

    // Verify at least one participation appears
    cy.get('[data-cy="volunteer-profiles-table"] tbody tr').should(
      'have.length.greaterThan',
      0,
    );
  });
});
