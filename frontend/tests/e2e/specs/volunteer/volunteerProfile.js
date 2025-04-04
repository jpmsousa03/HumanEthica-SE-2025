describe('Volunteer', () => {
    beforeEach(() => {
        cy.visit('/');
    });

    it('verifies profiles list', () => {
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