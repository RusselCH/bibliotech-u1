// Cada ejecución usa datos únicos para no chocar con los de una ejecución anterior.
Cypress.Commands.add('codigoUnico', () => Date.now().toString().slice(-8));
