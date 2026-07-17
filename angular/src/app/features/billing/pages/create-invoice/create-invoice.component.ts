import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { BillingService } from '../../services/billing.service';
import { Invoice } from '../../models/invoice.model';

/**
 * Presentation : lit le formulaire, appelle BillingService, affiche le
 * resultat. Aucune regle metier ici, aucun HttpClient injecte directement.
 *
 * Les Validators ci-dessous sont une couche UX (feedback immediat) ; la
 * verite metier reste assertValidInvoiceDraft() dans models/invoice.rules.ts,
 * appelee par BillingService quoi qu'il arrive.
 */
@Component({
  selector: 'app-create-invoice',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './create-invoice.component.html',
})
export class CreateInvoiceComponent {
  private readonly fb = inject(FormBuilder);
  private readonly billing = inject(BillingService);

  readonly submitting = this.billing.submitting;
  readonly error = this.billing.error;
  readonly createdInvoice = signal<Invoice | null>(null);

  readonly form = this.fb.nonNullable.group({
    clientName: ['', [Validators.required, Validators.minLength(2)]],
    amount: [0, [Validators.required, Validators.min(0)]],
    currency: ['XAF', [Validators.required, Validators.pattern(/^[A-Za-z]{3}$/)]],
  });

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.billing.createInvoice(this.form.getRawValue()).subscribe({
      next: (invoice) => this.createdInvoice.set(invoice),
    });
  }
}
