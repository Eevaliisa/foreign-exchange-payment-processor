import {Currency} from '../types/currency.type';

export interface CreateInvoiceRequest {
  recipient: string;
  invoiceSum: number;
  currency: Currency;
  iban: string;
}
