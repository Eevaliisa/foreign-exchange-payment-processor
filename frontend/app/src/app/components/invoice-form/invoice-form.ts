import { Component, inject, signal, viewChild, output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, FormGroupDirective, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { InvoiceService } from '../../services/invoice.service';
import { Currency } from '../../types/currency.type';

@Component({
  selector: 'app-invoice-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatCardModule
  ],
  templateUrl: './invoice-form.html',
  styleUrl: './invoice-form.scss',
})
export class InvoiceFormComponent {
  private fb = inject(FormBuilder);
  private invoiceService = inject(InvoiceService);

  formDirective = viewChild.required(FormGroupDirective);
  invoiceCreated = output<void>();

  currencies: Currency[] = ['EUR', 'USD', 'GBP'];
  successMessage = signal('');
  errorMessage = signal('');

  invoiceForm: FormGroup = this.fb.group({
    recipient: ['', [Validators.required]],
    invoiceSum: ['', [Validators.required, Validators.min(0.01)]],
    currency: ['EUR', [Validators.required]],
    iban: ['', [Validators.required]]
  });

  onSubmit(): void {
    if (this.invoiceForm.valid) {
      this.successMessage.set('');
      this.errorMessage.set('');

      this.invoiceService.createInvoice(this.invoiceForm.value).subscribe({
        next: (response) => {
          this.successMessage.set('Invoice created successfully!');

          this.formDirective()?.resetForm({ currency: 'EUR' });

          this.invoiceCreated.emit();

          setTimeout(() => {
            this.successMessage.set('');
          }, 5000);
        },
        error: (error) => {
          if (error.status === 400 && error.error?.errors) {
            const errorMessages = error.error.errors
              .map((err: any) => `${err.field}: ${err.message}`)
              .join(', ');
            this.errorMessage.set(`Validation error: ${errorMessages}`);
          } else if (error.status >= 500) {
            this.errorMessage.set('Server error, please try again later.');
          } else if (error.status === 0) {
            this.errorMessage.set('Network error, please check your connection.');
          } else {
            this.errorMessage.set('An error occurred while creating the invoice.');
          }
        }
      });
    }
  }

  hasError(field: string, error: string): boolean {
    const control = this.invoiceForm.get(field);
    return !!(control && control.hasError(error) && (control.dirty || control.touched));
  }

  getErrorMessage(field: string): string {
    const control = this.invoiceForm.get(field);
    if (!control) return '';

    if (control.hasError('required')) {
      return `${this.getFieldLabel(field)} is required`;
    }
    if (control.hasError('min')) {
      return `${this.getFieldLabel(field)} must be greater than 0`;
    }
    return '';
  }

  private getFieldLabel(field: string): string {
    const labels: { [key: string]: string } = {
      recipient: 'Recipient',
      invoiceSum: 'Invoice Sum',
      currency: 'Currency',
      iban: 'IBAN'
    };
    return labels[field] || field;
  }

}
