import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface EventoRegistrado {
  tipo: string;
  detalle: string;
  fecha: string;
  pedidoId: number | null;
}

export type ColaDemo = 'notificaciones' | 'cocina' | 'facturacion';

@Injectable({ providedIn: 'root' })
export class EventosService {
  private readonly baseUrl = environment.ordersApiUrl;

  constructor(private http: HttpClient) {}

  historial(): Observable<EventoRegistrado[]> {
    return this.http.get<EventoRegistrado[]>(`${this.baseUrl}/notifications/history`);
  }

  simularErrorDlq(pedidoId: number, cola: ColaDemo): Observable<void> {
    return this.http.post<void>(
      `${this.baseUrl}/orders/${pedidoId}/simular-error-dlq?cola=${cola}`,
      null
    );
  }
}
