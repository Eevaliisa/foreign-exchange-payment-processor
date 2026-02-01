import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CreateInvoiceRequest, InvoiceResponse, PagedInvoiceResponse } from '../models';

@Injectable({
  providedIn: 'root'
})
export class InvoiceService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/invoices';

  createInvoice(invoice: CreateInvoiceRequest): Observable<InvoiceResponse> {
    return this.http.post<InvoiceResponse>(this.apiUrl, invoice);
  }

  getInvoices(page: number = 0, size: number = 20): Observable<PagedInvoiceResponse> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    return this.http.get<PagedInvoiceResponse>(this.apiUrl, { params });
  }
}
