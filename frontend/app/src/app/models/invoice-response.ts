import {Currency} from '../types/currency.type';

export interface InvoiceResponse {
  id: string;
  createdAt: string;
  recipient: string;
  sum: number;
  currency: Currency;
  serviceFee: number;
}
