import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

import {
  TransactionAuthorizationRequest,
  TransactionAuthorizationResponse,
  TransactionDetails,
  TransactionFilters,
  TransactionSummary
} from '../models/transaction.model';

@Injectable({ providedIn: 'root' })
export class TransactionsApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api/v1/transactions';

  authorize(payload: TransactionAuthorizationRequest) {
    return this.http.post<TransactionAuthorizationResponse>(`${this.baseUrl}/authorize`, payload);
  }

  listTransactions(filters: TransactionFilters = {}) {
    let params = new HttpParams();

    if (filters.startDate) {
      params = params.set('startDate', filters.startDate);
    }

    if (filters.endDate) {
      params = params.set('endDate', filters.endDate);
    }

    return this.http.get<TransactionSummary[]>(this.baseUrl, { params });
  }

  listCardTransactions(cardId: string, filters: Omit<TransactionFilters, 'cardId'> = {}) {
    let params = new HttpParams();

    if (filters.startDate) {
      params = params.set('startDate', filters.startDate);
    }

    if (filters.endDate) {
      params = params.set('endDate', filters.endDate);
    }

    return this.http.get<TransactionSummary[]>(`/api/v1/cards/${cardId}/transactions`, { params });
  }

  getTransactionById(transactionId: string) {
    return this.http.get<TransactionDetails>(`${this.baseUrl}/${transactionId}`);
  }
}
