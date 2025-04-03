describe('Volunteer', () => {
  beforeEach(() => {
    cy.demoVolunteerLogin()
  });

  afterEach(() => {
    cy.logout();
  });

  it('close', () => {

  });

  // Verify at least one participation appears
  cy.get('[data-cy="volunteerSelectedParticipationsTable"] tbody tr').should(
      'have.length.greaterThan',
      0,
  );
});
