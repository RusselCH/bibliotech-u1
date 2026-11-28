describe('Flujo 2 · Registrar un estudiante (RN-02)', () => {
  it('registra un estudiante y queda ACTIVO en el selector de préstamos', () => {
    cy.codigoUnico().then(dni => {
      cy.visit('/prestamos');
      cy.get('[data-cy="dni"]').type(dni);
      cy.get('[data-cy="nombre"]').type('Estudiante Cypress');
      cy.get('[data-cy="btn-registrar-estudiante"]').click();

      cy.get('[data-cy="mensaje-ok"]').should('contain', 'Estudiante Cypress').and('contain', 'ACTIVO');
      cy.get('[data-cy="select-estudiante"]').should('contain', `Estudiante Cypress (${dni} · ACTIVO)`);
      cy.screenshot('flujo2-estudiante-registrado');

      // El mismo DNI otra vez es rechazado por el backend
      cy.get('[data-cy="dni"]').type(dni);
      cy.get('[data-cy="nombre"]').type('Duplicado');
      cy.get('[data-cy="btn-registrar-estudiante"]').click();
      cy.get('[data-cy="mensaje-error"]').should('contain', 'Ya existe un estudiante');
    });
  });
});
