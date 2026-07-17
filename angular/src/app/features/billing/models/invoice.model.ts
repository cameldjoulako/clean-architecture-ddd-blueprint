/**
 * Formes du Domain (camelCase). Pas de classe, pas de decorateur Angular :
 * de simples types, au meme titre que les *.model.ts du reste du projet.
 */
export type InvoiceStatus = 'draft' | 'paid';

export interface Invoice {
  readonly id: string;
  readonly clientName: string;
  readonly amount: number;
  readonly currency: string;
  readonly issuedAt: string;
  readonly status: InvoiceStatus;
}

/** Ce qu'on connait avant que le serveur n'assigne id/issuedAt/status. */
export interface CreateInvoicePayload {
  readonly clientName: string;
  readonly amount: number;
  readonly currency: string;
}
