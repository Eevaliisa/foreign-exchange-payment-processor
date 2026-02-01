import { InvoiceResponse } from './invoice-response';

export interface PagedInvoiceResponse {
  content: InvoiceResponse[];
  totalElements: number;
  totalPages: number;
  currentPage: number;
  pageSize: number;
}
