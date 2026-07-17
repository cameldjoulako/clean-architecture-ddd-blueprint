import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, catchError, map, tap, throwError } from 'rxjs';
import { CreateInvoicePayload, Invoice, InvoiceStatus } from '../models/invoice.model';
import { assertValidInvoiceDraft } from '../models/invoice.rules';

// Forme brute (snake_case) renvoyee par l'API, mappee vers Invoice (camelCase).
// Correspond au contrat du module Billing Laravel (POST /api/billing/invoices,
// voir laravel/README.md). Le module spring-boot/ expose le meme endpoint mais
// en camelCase par defaut (Jackson sans property-naming-strategy) : voir
// angular/README.md, section "Attention au contrat JSON".
interface ApiInvoice {
  id: string;
  client_name: string;
  amount: number;
  currency: string;
  issued_at: string;
  status: InvoiceStatus;
}

interface ApiCreateInvoicePayload {
  client_name: string;
  amount: number;
  currency: string;
}

/**
 * Couche unique Application + Infrastructure : pas de separation en
 * Use Case + Repository ici, une seule implementation reelle existe (l'API
 * HTTP), separer les deux n'apporterait aucune testabilite ou flexibilite
 * supplementaire. Voir angular/README.md, section "Pourquoi pas de
 * Repository".
 */
@Injectable({ providedIn: 'root' })
export class BillingService {
  private readonly http = inject(HttpClient);

  private readonly _submitting = signal(false);
  private readonly _error = signal<string | null>(null);

  readonly submitting = this._submitting.asReadonly();
  readonly error = this._error.asReadonly();

  createInvoice(payload: CreateInvoicePayload): Observable<Invoice> {
    assertValidInvoiceDraft(payload);

    this._submitting.set(true);
    this._error.set(null);

    const body: ApiCreateInvoicePayload = {
      client_name: payload.clientName,
      amount: payload.amount,
      currency: payload.currency,
    };

    return this.http.post<ApiInvoice>('/api/billing/invoices', body).pipe(
      map((response) => this.toDomain(response)),
      tap(() => this._submitting.set(false)),
      catchError((err: unknown) => {
        this._submitting.set(false);
        this._error.set(err instanceof Error ? err.message : 'Erreur inattendue lors de la creation de la facture');
        return throwError(() => err);
      }),
    );
  }

  private toDomain(response: ApiInvoice): Invoice {
    return {
      id: response.id,
      clientName: response.client_name,
      amount: response.amount,
      currency: response.currency,
      issuedAt: response.issued_at,
      status: response.status,
    };
  }
}
