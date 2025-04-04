Cypress.Commands.add('selectDateTimePickerDate', () => {
  cy.get(
    '.datetimepicker > .datepicker > .datepicker-buttons-container > .datepicker-button > .datepicker-button-content'
  )
    .filter(':visible')
    .first()
    .click({force: true});
});


