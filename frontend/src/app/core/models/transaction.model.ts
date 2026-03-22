export type TransactionType = 'DEBIT' | 'CREDIT';
export type TransactionStatus = 'APPROVED' | 'DECLINED';

export interface FieldValidationError {
  field: string;
  message: string;
}

export interface ApiErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  errorCode: string;
  transactionId: string | null;
  fieldErrors: FieldValidationError[];
}

export interface TransactionAuthorizationRequest {
  cardId: string;
  reference: string;
  merchantName: string;
  amount: number;
  transactionType: TransactionType;
}

export interface TransactionAuthorizationResponse {
  transactionId: string;
  reference: string;
  status: TransactionStatus;
  message: string;
  amount: number;
  transactionType: TransactionType;
  availableBalance: number;
  availableLimit: number;
  createdAt: string;
}

export interface TransactionSummary {
  id: string;
  reference: string;
  merchantName: string;
  amount: number;
  transactionType: TransactionType;
  transactionStatus: TransactionStatus;
  createdAt: string;
}

export interface TransactionDetails {
  id: string;
  cardId: string;
  cardNumberMask: string;
  accountId: string;
  reference: string;
  merchantName: string;
  amount: number;
  transactionType: TransactionType;
  transactionStatus: TransactionStatus;
  failureReason: string | null;
  createdAt: string;
}

export interface TransactionFilters {
  cardId?: string;
  startDate?: string;
  endDate?: string;
}

