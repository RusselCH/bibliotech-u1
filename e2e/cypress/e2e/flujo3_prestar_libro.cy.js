describe('Flujo 3 · Prestar un libro y ver bajar sus ejemplares (RN-03 y RN-04)', () => {
  const api = () => Cypress.env('apiUrl');

  it('el préstamo baja un ejemplar y la devolución lo restituye', () => {
    cy.codigoUnico().then(codigo => {
      const titulo = `Libro E2E ${codigo}`;
      // Datos controlados creados por la API
      cy.request('POST', `${api()}/libros`, {
        isbn: `979-${codigo}`, titulo, autor: 'Cypress', ejemplaresDisponibles: 2
      }).its('status').should('eq', 201);
      cy.request('POST', `${api()}/estudiantes`, { dni: codigo, nombre: `Lector ${codigo}` })
        .its('status').should('eq', 201);

      // Antes: 2 ejemplares
      cy.visit('/libros');
      cy.contains('[data-cy="fila-libro"]', titulo).find('[data-cy="ejemplares-libro"]').should('have.text', '2');

      // Prestar desde la pantalla 2
      cy.get('[data-cy="nav-prestamos"]').click();
      cy.get('[data-cy="select-estudiante"]').select(`Lector ${codigo} (${codigo} · ACTIVO)`);
      cy.get('[data-cy="select-libro"]').select(`${titulo} · 2 ejemplares`);
      cy.get('[data-cy="btn-prestar"]').click();
      cy.get('[data-cy="mensaje-ok"]').should('contain', 'Préstamo registrado');
      cy.get('[data-cy="select-libro"]').should('contain', `${titulo} · 1 ejemplares`);
      cy.screenshot('flujo3-prestamo-registrado');

      // Después: 1 ejemplar en el catálogo
      cy.get('[data-cy="nav-libros"]').click();
      cy.contains('[data-cy="fila-libro"]', titulo).find('[data-cy="ejemplares-libro"]').should('have.text', '1');
      cy.screenshot('flujo3-ejemplares-bajaron');

      // Devolver (RN-04) y comprobar que vuelve a 2
      cy.get('[data-cy="nav-prestamos"]').click();
      cy.contains('[data-cy="fila-prestamo"]', titulo).find('[data-cy="btn-devolver"]').click();
      cy.get('[data-cy="mensaje-ok"]').should('contain', 'devuelto');
      cy.contains('[data-cy="fila-prestamo"]', titulo).find('[data-cy="estado-prestamo"]').should('have.text', 'DEVUELTO');
      cy.get('[data-cy="nav-libros"]').click();
      cy.contains('[data-cy="fila-libro"]', titulo).find('[data-cy="ejemplares-libro"]').should('have.text', '2');
    });
  });

  it('muestra el rechazo cuando el libro no tiene ejemplares', () => {
    cy.visit('/prestamos');
    cy.get('[data-cy="select-estudiante"]').select('Ana Quispe (70000001 · ACTIVO)');
    cy.get('[data-cy="select-libro"]').select('Effective Java · 0 ejemplares');
    cy.get('[data-cy="btn-prestar"]').click();
    cy.get('[data-cy="mensaje-error"]').should('contain', 'no tiene ejemplares disponibles');
    cy.screenshot('flujo3-rechazo-sin-ejemplares');
  });
});
