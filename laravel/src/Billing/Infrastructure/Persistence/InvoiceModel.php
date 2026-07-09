<?php

declare(strict_types=1);

namespace App\Modules\Billing\Infrastructure\Persistence;

use Illuminate\Database\Eloquent\Model;

/**
 * Model Eloquent, purement technique, separe de l'entite de Domain (Invoice).
 * C'est ce qui permet au Domain de rester pur. Le mapping entre les deux se
 * fait dans EloquentInvoiceRepository.
 */
final class InvoiceModel extends Model
{
    protected $table = 'invoices';

    public $incrementing = false;

    protected $keyType = 'string';

    protected $fillable = ['id', 'client_name', 'amount', 'currency', 'issued_at', 'status'];
}
