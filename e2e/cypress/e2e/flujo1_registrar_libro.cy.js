describe('Flujo 1 · Registrar un libro y verlo en la lista (RN-01)', () => {
  it('muestra los errores de validación si faltan datos', () => {
    cy.visit('/libros');
    cy.get('[data-cy="ejemplares"]').clear().type('-2');
    cy.get('[data-cy="btn-registrar-libro"]').click();
    cy.get('[data-cy="error-isbn"]').should('contain', 'obligatorio');
    cy.get('[data-cy="error-titulo"]').should('be.visible');
    cy.get('[data-cy="error-ejemplares"]').should('contain', 'negativos');
    cy.screenshot('flujo1-validaciones');
  });

  it('registra un libro nuevo y aparece en el catálogo como DISPONIBLE', () => {
    cy.codigoUnico().then(codigo => {
      const isbn = `978-${codigo}`;
      cy.visit('/libros');
      cy.get('[data-cy="isbn"]').type(isbn);
      cy.get('[data-cy="titulo"]').type('Pruebas de Software con Cypress');
      cy.get('[data-cy="autor"]').type('Equipo QA BiblioTech');
      cy.get('[data-cy="ejemplares"]').clear().type('4');
      cy.get('[data-cy="btn-registrar-libro"]').click();

      cy.get('[data-cy="mensaje-ok"]').should('contain', 'registrado');
      cy.contains('[data-cy="fila-libro"]', isbn)
        .should('contain', 'Pruebas de Software con Cypress')
        .and('contain', 'DISPONIBLE');
      cy.screenshot('flujo1-libro-registrado');
    });
  });
});
