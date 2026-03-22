import { HttpErrorResponse } from '@angular/common/http';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { ApiErrorResponse, TransactionAuthorizationResponse, TransactionType } from '../../core/models/transaction.model';
import { DEMO_CARDS } from '../../core/models/demo-cards';
import { TransactionsApiService } from '../../core/services/transactions-api.service';

@Component({
  selector: 'app-authorize-page',
  imports: [CurrencyPipe, DatePipe, ReactiveFormsModule],
  templateUrl: './authorize-page.component.html',
  styleUrl: './authorize-page.component.scss'
})
export class AuthorizePageComponent {
  private readonly formBuilder = inject(FormBuilder);
  private readonly transactionsApiService = inject(TransactionsApiService);

  protected readonly submitting = signal(false);
  protected readonly response = signal<TransactionAuthorizationResponse | null>(null);
  protected readonly errorResponse = signal<ApiErrorResponse | null>(null);
  protected readonly demoCards = DEMO_CARDS;
  protected readonly transactionTypes: TransactionType[] = ['DEBIT', 'CREDIT'];

  protected readonly authorizationForm = this.formBuilder.nonNullable.group({
    cardId: ['', [Validators.required]],
    reference: [this.generateReference(), [Validators.required, Validators.maxLength(60)]],
    merchantName: ['', [Validators.required, Validators.maxLength(120)]],
    amount: [0, [Validators.required, Validators.min(0.01)]],
    transactionType: ['DEBIT' as TransactionType, [Validators.required]]
  });

  protected loadDemoCard(cardId: string): void {
    this.authorizationForm.patchValue({ cardId });
  }

  protected resetForm(): void {
    this.authorizationForm.reset({
      cardId: '',
      reference: this.generateReference(),
      merchantName: '',
      amount: 0,
      transactionType: 'DEBIT'
    });
    this.response.set(null);
    this.errorResponse.set(null);
  }

  protected submitAuthorization(): void {
    if (this.authorizationForm.invalid) {
      this.authorizationForm.markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    this.response.set(null);
    this.errorResponse.set(null);

    this.transactionsApiService.authorize(this.authorizationForm.getRawValue()).subscribe({
      next: (response) => {
        this.response.set(response);
        this.submitting.set(false);
      },
      error: (errorResponse: HttpErrorResponse) => {
        this.errorResponse.set((errorResponse.error as ApiErrorResponse) ?? null);
        this.submitting.set(false);
      }
    });
  }

  protected hasError(controlName: 'cardId' | 'reference' | 'merchantName' | 'amount'): boolean {
    const control = this.authorizationForm.controls[controlName];
    return control.invalid && (control.dirty || control.touched);
  }

  protected fieldError(controlName: 'cardId' | 'reference' | 'merchantName' | 'amount'): string {
    const control = this.authorizationForm.controls[controlName];

    if (control.hasError('required')) {
      return 'This field is required.';
    }

    if (control.hasError('maxlength')) {
      return 'The value is longer than the allowed size.';
    }

    if (control.hasError('min')) {
      return 'Amount must be greater than zero.';
    }

    return '';
  }

  private generateReference(): string {
    return `AUTH-FE-${Date.now()}`;
  }
}
