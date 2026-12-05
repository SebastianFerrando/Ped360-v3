import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ColaDemo, EventoRegistrado, EventosService } from '../../services/eventos.service';

@Component({
  selector: 'app-eventos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './eventos.html'
})
export class EventosComponent implements OnInit {
  eventos = signal<EventoRegistrado[]>([]);
  error = signal('');
  aviso = signal('');
  pedidoId = signal<number | null>(null);
  cola = signal<ColaDemo>('notificaciones');

  constructor(private eventosService: EventosService) {}

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.error.set('');
    this.eventosService.historial().subscribe({
      next: (eventos) => this.eventos.set([...eventos].reverse()),
      error: (err) => this.error.set('No se pudo cargar el historial: ' + (err.error?.mensaje ?? err.message))
    });
  }

  simularError(): void {
    const id = this.pedidoId();
    if (!id) {
      return;
    }
    this.error.set('');
    this.aviso.set('');
    this.eventosService.simularErrorDlq(id, this.cola()).subscribe({
      next: () => this.aviso.set(`Mensaje con fallo enviado a la cola de ${this.cola()}.`),
      error: (err) => this.error.set(err.error?.mensaje ?? 'No se pudo enviar el mensaje de prueba.')
    });
  }
}
