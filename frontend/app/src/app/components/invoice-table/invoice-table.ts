import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { InvoiceService } from '../../services/invoice.service';
import { InvoiceResponse } from '../../models/invoice-response';
import { PagedInvoiceResponse } from '../../models/paged-invoice-response';

@Component({
  selector: 'app-invoice-table',
  standalone: true,
  imports: [CommonModule, MatTableModule, MatPaginatorModule],
  templateUrl: './invoice-table.html',
  styleUrl: './invoice-table.scss',
})
export class InvoiceTableComponent implements OnInit {
  private invoiceService = inject(InvoiceService);

  displayedColumns: string[] = ['createdAt', 'recipient', 'sum', 'currency', 'serviceFee'];
  dataSource = signal<InvoiceResponse[]>([]);
  totalElements = signal(0);
  pageSize = 20;
  currentPage = signal(0);

  ngOnInit(): void {
    this.loadInvoices();
  }

  loadInvoices(page: number = 0): void {
    this.invoiceService.getInvoices(page, this.pageSize).subscribe({
      next: (response: PagedInvoiceResponse) => {
        this.dataSource.set(response.content);
        this.totalElements.set(response.totalElements);
        this.currentPage.set(response.currentPage);
      },
      error: (error) => {
        console.error('Error loading invoices:', error);
      }
    });
  }

  onPageChange(event: PageEvent): void {
    this.loadInvoices(event.pageIndex);
  }

  refresh(): void {
    this.loadInvoices(this.currentPage());
  }
}
