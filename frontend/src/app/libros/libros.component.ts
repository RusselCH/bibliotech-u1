import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { LibroService } from './libro.service';
import { Libro } from './libro.model';

/** Pantalla 1 · Catálogo de libros (RN-01). */
@Component({
  selector: 'app-libros',
  imports: [ReactiveFormsModule],
  templateUrl: './libros.component.html'
})
export class LibrosComponent implements OnInit {
  private readonly libroService = inject(LibroService);
  private readonly fb = inject(FormBuilder);

  libros: Libro[] = [];
  mensaje = '';
  error = '';

  form = this.fb.nonNullable.group({
    isbn: ['', Validators.required],
    titulo: ['', Validators.required],
    autor: ['', Validators.required],
    ejemplaresDisponibles: [1, [Validators.required, Validators.min(0)]]
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.libroService.listar().subscribe({
      next: libros => (this.libros = libros),
      error: () => (this.error = 'No se pudo conectar con el servidor')
    });
  }

  invalido(campo: string): boolean {
    const control = this.form.get(campo);
    return !!control && control.invalid && (control.touched || control.dirty);
  }

  registrar(): void {
    this.mensaje = '';
    this.error = '';
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.libroService.registrar(this.form.getRawValue()).subscribe({
      next: libro => {
        this.mensaje = `Libro "${libro.titulo}" registrado`;
        this.form.reset();
        this.cargar();
      },
      error: (e: HttpErrorResponse) => (this.error = e.error?.mensaje ?? 'No se pudo registrar el libro')
    });
  }
}
