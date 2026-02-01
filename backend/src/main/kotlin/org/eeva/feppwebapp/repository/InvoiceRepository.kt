package org.eeva.feppwebapp.repository

import java.util.UUID
import org.eeva.feppwebapp.entity.Invoice
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface InvoiceRepository : JpaRepository<Invoice, UUID>
