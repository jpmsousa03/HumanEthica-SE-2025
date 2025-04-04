describe('ActivitySuggestion', () => {
  beforeEach(() => {
    cy.deleteAllButArs();
    cy.createDemoEntities();
    cy.fixture('activitySuggestions.json').then((data) => {
      cy.createActivitySuggestions(data.suggestions);
    });
  });

  afterEach(() => {
    cy.deleteAllButArs();
  });

  it('creates and manages activity suggestions', () => {
    const NAME = 'Elderly Play Time';
    const REGION = 'Lisbon';
    const NUMBER = '3';
    const DESCRIPTION = 'Play card games with elderly over 80';
    const INTITUTION = 'DEMO INSTITUTION';

    cy.demoVolunteerLogin();

    cy.intercept('GET', '/activitySuggestions/volunteer/*').as('getVolunteerSuggestions');

    cy.get('[data-cy="volunteerActivitySuggestions"]').click();
    cy.wait('@getVolunteerSuggestions');

    cy.get('[data-cy="volunteerActivitySuggestionsTable"] tbody tr')
      .should('have.length', 2);
    
    

    // Create a new suggestion
    cy.get('[data-cy="newActivitySuggestion"]').click();
    cy.get('[data-cy="nameInput"]').type(NAME);
    cy.get('[data-cy="regionInput"]').type(REGION);
    cy.get('[data-cy="participantsNumberInput"]').type(NUMBER);
    cy.get('[data-cy="descriptionInput"]').type(DESCRIPTION);
    cy.get('#applicationDeadlineInput-input').click().should('be.visible');
    cy.get('#applicationDeadlineInput-input').click();
    cy.selectDateTimePickerDate();
    cy.get('#startingDateInput-input').click().should('be.visible');
    cy.get('#startingDateInput-input').click();
    cy.selectDateTimePickerDate();
    cy.get('#endingDateInput-input').click().should('be.visible');
    cy.get('#endingDateInput-input').click();
    cy.selectDateTimePickerDate();
    cy.get('[data-cy="institutionSelect"]').click();
    cy.get('div.v-select-list').should('be.visible');
    cy.get('div.v-select-list') 
      .contains('.v-list-item__title', /.+/)
      .first()
      .click();

    // Intercept the POST
    cy.intercept('POST', '/activitySuggestions/institution/*', (req) => {
      req.body = {
        applicationDeadline: '2026-01-13T12:00:00+00:00',
        startingDate: '2026-01-14T12:00:00+00:00',
        endingDate: '2026-01-15T12:00:00+00:00'
      };
    }).as('register');

    cy.get('[data-cy="saveActivitySuggestion"]').click();

    cy.wait('@register');

    // we expect 3 total suggestions
    cy.get('[data-cy="volunteerActivitySuggestionsTable"] tbody tr')
      .should('have.length', 3)
      .eq(2).children().eq(0).should('contain', NAME);
    cy.get('[data-cy="volunteerActivitySuggestionsTable"] tbody tr')
      .eq(2).children().eq(4).should('contain', NUMBER);
    cy.get('[data-cy="volunteerActivitySuggestionsTable"] tbody tr')
      .eq(2).children().eq(1).should('contain', INTITUTION);
    cy.logout();

    cy.demoMemberLogin();
    cy.intercept('GET', '/activitySuggestions/institution/*').as('getMemberSuggestions');
    cy.intercept('PUT', '/activitySuggestions/*/approve').as('approveSuggestion');
    cy.intercept('PUT', '/activitySuggestions/*/reject').as('rejectSuggestion');

    cy.get('[data-cy="institution"]').click();
    cy.get('[data-cy="activitysuggestions"]').click();
    cy.wait('@getMemberSuggestions');

    cy.get('[data-cy="memberActivitySuggestionsTable"] tbody tr')
    .should('have.length', 3)
    .eq(2)
    .within(() => {
      cy.get('[data-cy="approveActivitySuggestionButton"]').click();
    });

    cy.wait('@approveSuggestion');
    cy.logout();

    cy.demoVolunteerLogin();
    cy.get('[data-cy="volunteerActivitySuggestions"]').click();
    cy.get('[data-cy="volunteerActivitySuggestionsTable"] tbody tr')
      .eq(2).children().eq(9).should('contain', 'APPROVED');
    cy.logout();

    cy.demoMemberLogin();
    cy.get('[data-cy="institution"]').click();
    cy.get('[data-cy="activitysuggestions"]').click();
    cy.get('[data-cy="memberActivitySuggestionsTable"] tbody tr')
    .should('have.length', 3)
    .eq(2)
    .within(() => {
      cy.get('[data-cy="rejectActivitySuggestionButton"]').click();
    });
    cy.wait('@rejectSuggestion');
    cy.logout();

    cy.demoVolunteerLogin();
    cy.get('[data-cy="volunteerActivitySuggestions"]').click();
    cy.get('[data-cy="volunteerActivitySuggestionsTable"] tbody tr')
      .eq(2).children().eq(9).should('contain', 'REJECTED');
    cy.logout();
  });
});


