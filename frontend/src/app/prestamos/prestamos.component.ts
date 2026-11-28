import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { PrestamoService } from './prestamo.service';
import { LibroService } from '../libros/libro.service';
import { Estudiante, Prestamo } from './prestamo.model';
import { Libro } from '../libros/libro.model';

/** Pantalla 2 · Registrar préstamo y devolver (RN-03 y RN-04). */
@Component({
  selector: 'app-prestamos',
  imports: [ReactiveFormsModule],
  templateUrl: './prestamos.component.html'
})
export class PrestamosComponent implements OnInit {
  private readonly prestamoService = inject(PrestamoService);
  private readonly libroService = inject(LibroService);
  private readonly fb = inject(FormBuilder);

  prestamos: Prestamo[] = [];
  estudiantes: Estudiante[] = [];
  libros: Libro[] = [];
  mensaje = '';
  error = '';

  formPrestamo = this.fb.group({
    estudianteId: [null as number | null, Validators.required],
    libroId: [null as number | null, Validators.required]
  });

  formEstudiante = this.fb.nonNullable.group({
    dni: ['', [Validators.required, Validators.pattern(/^\d{8}$/)]],
    nombre: ['', Validators.required]
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.prestamoService.listar().subscribe(p => (this.prestamos = p));
    this.prestamoService.listarEstudiantes().subscribe(e => (this.estudiantes = e));
    this.libroService.listar().subscribe(l => (this.libros = l));
  }

  registrarPrestamo(): void {
    this.limpiar();
    const { estudianteId, libroId } = this.formPrestamo.getRawValue();
    if (this.formPrestamo.invalid || estudianteId == null || libroId == null) {
      this.error = 'Seleccione un estudiante y un libro';
      return;
    }
    this.prestamoService.registrar(Number(estudianteId), Number(libroId)).subscribe({
      next: p => {
        this.mensaje = `Préstamo registrado: "${p.libro.titulo}" para ${p.estudiante.nombre}`;
        this.cargar();
      },
      error: (e: HttpErrorResponse) => this.mostrarError(e)
    });
  }

  devolver(prestamo: Prestamo): void {
    this.limpiar();
    this.prestamoService.devolver(prestamo.id).subscribe({
      next: () => {
        this.mensaje = `Libro "${prestamo.libro.titulo}" devuelto`;
        this.cargar();
      },
      error: (e: HttpErrorResponse) => this.mostrarError(e)
    });
  }

  registrarEstudiante(): void {
    this.limpiar();
    if (this.formEstudiante.invalid) {
      this.formEstudiante.markAllAsTouched();
      this.error = 'El DNI debe tener 8 dígitos y el nombre es obligatorio';
      return;
    }
    this.prestamoService.registrarEstudiante(this.formEstudiante.getRawValue()).subscribe({
      next: e => {
        this.mensaje = `Estudiante ${e.nombre} registrado (${e.estado})`;
        this.formEstudiante.reset();
        this.cargar();
      },
      error: (e: HttpErrorResponse) => this.mostrarError(e)
    });
  }

  private mostrarError(e: HttpErrorResponse): void {
    this.error = e.error?.mensaje ?? 'Ocurrió un error inesperado';
  }

  private limpiar(): void {
    this.mensaje = '';
    this.error = '';
  }
}
