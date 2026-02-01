import { Component, viewChild } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { HeaderComponent } from './components/header/header';
import { InvoiceFormComponent } from './components/invoice-form/invoice-form';
import { InvoiceTableComponent } from './components/invoice-table/invoice-table';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [HeaderComponent, InvoiceFormComponent, InvoiceTableComponent, MatCardModule],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App {
  invoiceTable = viewChild.required(InvoiceTableComponent);

  onInvoiceCreated(): void {
    this.invoiceTable()?.refresh();
  }
}
