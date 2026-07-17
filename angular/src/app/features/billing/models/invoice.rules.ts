import { CreateInvoicePayload } from './invoice.model';

/**
 * Regle metier, seule source de verite. Reutilisee a la fois par les
 * Validators Reactive Forms (feedback UX immediat, voir create-invoice.component.ts)
 * et par BillingService avant l'appel HTTP : les deux ne dupliquent jamais la
 * regle, ils l'appellent.
 */
export function assertValidInvoiceDraft(payload: CreateInvoicePayload): void {
  if (payload.clientName.trim().length < 2) {
    throw new Error('Le nom du client est obligatoire (2 caracteres minimum)');
  }
  if (payload.amount < 0) {
    throw new Error('Le montant ne peut pas etre negatif');
  }
  if (!/^[A-Z]{3}$/.test(payload.currency)) {
    throw new Error('La devise doit etre un code ISO 4217 (3 lettres majuscules)');
  }
}
