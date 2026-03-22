import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { HealthStatus } from '../../core/models/health.model';
import { TransactionSummary } from '../../core/models/transaction.model';
import { HealthApiService } from '../../core/services/health-api.service';
import { TransactionsApiService } from '../../core/services/transactions-api.service';

@Component({
  selector: 'app-dashboard-page',
  imports: [CurrencyPipe, DatePipe, RouterLink],
  templateUrl: './dashboard-page.component.html',
  styleUrl: './dashboard-page.component.scss'
})
export class DashboardPageComponent implements OnInit {
  private readonly healthApiService = inject(HealthApiService);
  private readonly transactionsApiService = inject(TransactionsApiService);

  protected readonly loading = signal(true);
  protected readonly errorMessage = signal('');
  protected readonly health = signal<HealthStatus | null>(null);
  protected readonly transactions = signal<TransactionSummary[]>([]);

  protected readonly recentTransactions = computed(() =>
    [...this.transactions()]
      .sort((left, right) => right.createdAt.localeCompare(left.createdAt))
      .slice(0, 6)
  );

  protected readonly stats = computed(() => {
    const transactions = this.transactions();
    const approvedTransactions = transactions.filter(
      (transaction) => transaction.transactionStatus === 'APPROVED'
    );
    const approvedAmount = approvedTransactions.reduce(
      (total, transaction) => total + transaction.amount,
      0
    );

    return {
      totalTransactions: transactions.length,
      approvedCount: approvedTransactions.length,
      declinedCount: transactions.filter((transaction) => transaction.transactionStatus === 'DECLINED')
        .length,
      approvedAmount
    };
  });

  ngOnInit(): void {
    this.loadDashboard();
  }

  protected badgeClass(status: TransactionSummary['transactionStatus']) {
    return status === 'APPROVED' ? 'status-badge status-approved' : 'status-badge status-declined';
  }

  protected typeClass(type: TransactionSummary['transactionType']) {
    return type === 'CREDIT' ? 'type-badge type-credit' : 'type-badge type-debit';
  }

  protected loadDashboard(): void {
    this.loading.set(true);
    this.errorMessage.set('');

    forkJoin({
      health: this.healthApiService.getHealth(),
      transactions: this.transactionsApiService.listTransactions()
    }).subscribe({
      next: ({ health, transactions }) => {
        this.health.set(health);
        this.transactions.set(transactions);
        this.loading.set(false);
      },
      error: () => {
        this.errorMessage.set(
          'The frontend could not load the current API status. Start the backend and try again.'
        );
        this.loading.set(false);
      }
    });
  }
}
