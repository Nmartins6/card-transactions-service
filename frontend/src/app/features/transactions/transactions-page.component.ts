import { HttpErrorResponse } from '@angular/common/http';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';

import { ApiErrorResponse, TransactionDetails, TransactionSummary } from '../../core/models/transaction.model';
import { TransactionsApiService } from '../../core/services/transactions-api.service';

@Component({
  selector: 'app-transactions-page',
  imports: [CurrencyPipe, DatePipe, ReactiveFormsModule],
  templateUrl: './transactions-page.component.html',
  styleUrl: './transactions-page.component.scss'
})
export class TransactionsPageComponent implements OnInit {
  private readonly formBuilder = inject(FormBuilder);
  private readonly transactionsApiService = inject(TransactionsApiService);

  protected readonly loading = signal(false);
  protected readonly detailLoading = signal(false);
  protected readonly errorMessage = signal('');
  protected readonly transactions = signal<TransactionSummary[]>([]);
  protected readonly selectedTransaction = signal<TransactionDetails | null>(null);
  protected readonly detailError = signal<ApiErrorResponse | null>(null);

  protected readonly filtersForm = this.formBuilder.nonNullable.group({
    cardId: [''],
    startDate: [''],
    endDate: ['']
  });

  ngOnInit(): void {
    this.loadTransactions();
  }

  protected loadTransactions(): void {
    const filters = this.filtersForm.getRawValue();

    this.loading.set(true);
    this.errorMessage.set('');

    const request$ = filters.cardId
      ? this.transactionsApiService.listCardTransactions(filters.cardId, {
          startDate: this.toStartInstant(filters.startDate),
          endDate: this.toEndInstant(filters.endDate)
        })
      : this.transactionsApiService.listTransactions({
          startDate: this.toStartInstant(filters.startDate),
          endDate: this.toEndInstant(filters.endDate)
        });

    request$.subscribe({
      next: (transactions) => {
        this.transactions.set(
          [...transactions].sort((left, right) => right.createdAt.localeCompare(left.createdAt))
        );
        this.loading.set(false);
      },
      error: () => {
        this.errorMessage.set('The transaction history could not be loaded with the selected filters.');
        this.loading.set(false);
      }
    });
  }

  protected clearFilters(): void {
    this.filtersForm.reset({
      cardId: '',
      startDate: '',
      endDate: ''
    });
    this.selectedTransaction.set(null);
    this.detailError.set(null);
    this.loadTransactions();
  }

  protected openDetails(transactionId: string): void {
    this.detailLoading.set(true);
    this.selectedTransaction.set(null);
    this.detailError.set(null);

    this.transactionsApiService.getTransactionById(transactionId).subscribe({
      next: (transaction) => {
        this.selectedTransaction.set(transaction);
        this.detailLoading.set(false);
      },
      error: (errorResponse: HttpErrorResponse) => {
        this.detailError.set((errorResponse.error as ApiErrorResponse) ?? null);
        this.detailLoading.set(false);
      }
    });
  }

  protected badgeClass(status: TransactionSummary['transactionStatus']) {
    return status === 'APPROVED' ? 'status-badge status-approved' : 'status-badge status-declined';
  }

  protected typeClass(type: TransactionSummary['transactionType']) {
    return type === 'CREDIT' ? 'type-badge type-credit' : 'type-badge type-debit';
  }

  private toStartInstant(dateValue: string): string | undefined {
    return dateValue ? `${dateValue}T00:00:00Z` : undefined;
  }

  private toEndInstant(dateValue: string): string | undefined {
    return dateValue ? `${dateValue}T23:59:59Z` : undefined;
  }
}
