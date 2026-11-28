import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from '../api.config';
import { Estudiante, Prestamo } from './prestamo.model';

@Injectable({ providedIn: 'root' })
export class PrestamoService {
  private readonly http = inject(HttpClient);

  listar(): Observable<Prestamo[]> {
    return this.http.get<Prestamo[]>(`${API_URL}/prestamos`);
  }

  registrar(estudianteId: number, libroId: number): Observable<Prestamo> {
    return this.http.post<Prestamo>(`${API_URL}/prestamos`, { estudianteId, libroId });
  }

  devolver(prestamoId: number): Observable<Prestamo> {
    return this.http.put<Prestamo>(`${API_URL}/prestamos/${prestamoId}/devolucion`, {});
  }

  listarEstudiantes(): Observable<Estudiante[]> {
    return this.http.get<Estudiante[]>(`${API_URL}/estudiantes`);
  }

  registrarEstudiante(estudiante: Estudiante): Observable<Estudiante> {
    return this.http.post<Estudiante>(`${API_URL}/estudiantes`, estudiante);
  }
}
