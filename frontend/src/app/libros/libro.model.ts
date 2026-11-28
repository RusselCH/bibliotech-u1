export interface Libro {
  id?: number;
  isbn: string;
  titulo: string;
  autor: string;
  ejemplaresDisponibles: number;
  estado?: 'DISPONIBLE' | 'NO DISPONIBLE';
}
