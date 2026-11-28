import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AppComponent } from './app.component';

describe('AppComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AppComponent],
      providers: [provideRouter([])]
    }).compileComponents();
  });

  it('muestra el título y los dos enlaces de navegación', () => {
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();
    const html: HTMLElement = fixture.nativeElement;
    expect(html.querySelector('h1')?.textContent).toContain('BiblioTech');
    expect(html.querySelectorAll('nav a').length).toBe(2);
  });
});
