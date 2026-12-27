package com.khedemti.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.khedemti.app.data.entity.CategoryEntity
import com.khedemti.app.data.entity.CompanyProfileEntity
import com.khedemti.app.data.entity.CustomerEntity
import com.khedemti.app.data.entity.DeliveryNoteEntity
import com.khedemti.app.data.entity.DeliveryNoteItemEntity
import com.khedemti.app.data.entity.DeliveryNoteWithItems
import com.khedemti.app.data.entity.DevisEntity
import com.khedemti.app.data.entity.DevisItemEntity
import com.khedemti.app.data.entity.DevisWithItems
import com.khedemti.app.data.entity.InvoiceEntity
import com.khedemti.app.data.entity.InvoiceItemEntity
import com.khedemti.app.data.entity.InvoiceWithDetails
import com.khedemti.app.data.entity.PaymentEntity
import com.khedemti.app.data.entity.ProductEntity
import com.khedemti.app.data.entity.ProductPurchaseEntity
import com.khedemti.app.data.entity.PurchaseOrderEntity
import com.khedemti.app.data.entity.PurchaseOrderItemEntity
import com.khedemti.app.data.entity.PurchaseOrderWithItems
import com.khedemti.app.data.entity.VendorEntity
import com.khedemti.app.data.entity.WorkTaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CompanyProfileDao {
    @Query("SELECT * FROM company_profile WHERE id = 1")
    fun observeProfile(): Flow<CompanyProfileEntity?>

    @Query("SELECT * FROM company_profile WHERE id = 1")
    suspend fun getProfile(): CompanyProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: CompanyProfileEntity)
}

@Dao
interface VendorDao {
    @Query("SELECT * FROM vendors ORDER BY name ASC")
    fun observeAll(): Flow<List<VendorEntity>>

    @Query("SELECT * FROM vendors ORDER BY id ASC")
    suspend fun getAll(): List<VendorEntity>

    @Query("SELECT * FROM vendors WHERE id = :id")
    suspend fun getById(id: Long): VendorEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vendor: VendorEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vendors: List<VendorEntity>)

    @Update
    suspend fun update(vendor: VendorEntity)

    @Delete
    suspend fun delete(vendor: VendorEntity)

    @Query("DELETE FROM vendors")
    suspend fun deleteAll()
}

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun observeAll(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers ORDER BY id ASC")
    suspend fun getAll(): List<CustomerEntity>

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun getById(id: Long): CustomerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(customer: CustomerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(customers: List<CustomerEntity>)

    @Update
    suspend fun update(customer: CustomerEntity)

    @Delete
    suspend fun delete(customer: CustomerEntity)

    @Query("DELETE FROM customers")
    suspend fun deleteAll()
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY id ASC")
    suspend fun getAll(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getById(id: Long): CategoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Update
    suspend fun update(category: CategoryEntity)

    @Delete
    suspend fun delete(category: CategoryEntity)

    @Query("DELETE FROM categories")
    suspend fun deleteAll()
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun observeAll(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products ORDER BY id ASC")
    suspend fun getAll(): List<ProductEntity>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getById(id: Long): ProductEntity?

    @Query("SELECT COUNT(*) FROM products WHERE vendorId = :vendorId")
    suspend fun countByVendorId(vendorId: Long): Int

    @Query("SELECT COUNT(*) FROM products WHERE categoryId = :categoryId OR LOWER(TRIM(category)) = LOWER(TRIM(:categoryName))")
    suspend fun countByCategory(categoryId: Long, categoryName: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Update
    suspend fun update(product: ProductEntity)

    @Delete
    suspend fun delete(product: ProductEntity)

    @Query("DELETE FROM products")
    suspend fun deleteAll()
}

@Dao
interface ProductPurchaseDao {
    @Query("SELECT * FROM product_purchases ORDER BY purchaseDate DESC, id DESC")
    fun observeAll(): Flow<List<ProductPurchaseEntity>>

    @Query("SELECT * FROM product_purchases ORDER BY id ASC")
    suspend fun getAll(): List<ProductPurchaseEntity>

    @Query("SELECT COUNT(*) FROM product_purchases WHERE productId = :productId")
    suspend fun countByProductId(productId: Long): Int

    @Query("SELECT COUNT(*) FROM product_purchases WHERE vendorId = :vendorId")
    suspend fun countByVendorId(vendorId: Long): Int

    @Query("SELECT COUNT(*) FROM product_purchases WHERE invoiceId = :invoiceId")
    suspend fun countByInvoiceId(invoiceId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(purchase: ProductPurchaseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(purchases: List<ProductPurchaseEntity>)

    @Update
    suspend fun update(purchase: ProductPurchaseEntity)

    @Delete
    suspend fun delete(purchase: ProductPurchaseEntity)

    @Query("DELETE FROM product_purchases")
    suspend fun deleteAll()
}

@Dao
interface DevisDao {
    @Transaction
    @Query("SELECT * FROM devis ORDER BY createdAt DESC, id DESC")
    fun observeAllWithItems(): Flow<List<DevisWithItems>>

    @Query("SELECT * FROM devis ORDER BY id ASC")
    suspend fun getAllDevis(): List<DevisEntity>

    @Query("SELECT * FROM devis_items ORDER BY id ASC")
    suspend fun getAllDevisItems(): List<DevisItemEntity>

    @Transaction
    @Query("SELECT * FROM devis WHERE id = :id")
    suspend fun getWithItems(id: Long): DevisWithItems?

    @Query("SELECT COUNT(*) FROM devis")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM devis WHERE customerId = :customerId")
    suspend fun countByCustomerId(customerId: Long): Int

    @Query("SELECT COUNT(*) FROM devis_items WHERE productId = :productId")
    suspend fun countItemsByProductId(productId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevis(devis: DevisEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllDevis(list: List<DevisEntity>)

    @Update
    suspend fun updateDevis(devis: DevisEntity)

    @Delete
    suspend fun deleteDevis(devis: DevisEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<DevisItemEntity>)

    @Query("DELETE FROM devis_items WHERE devisId = :devisId")
    suspend fun deleteItemsByDevisId(devisId: Long)

    @Query("DELETE FROM devis")
    suspend fun deleteAll()
}

@Dao
interface InvoiceDao {
    @Transaction
    @Query("SELECT * FROM invoices ORDER BY issueDate DESC, id DESC")
    fun observeAllWithDetails(): Flow<List<InvoiceWithDetails>>

    @Query("SELECT * FROM invoices ORDER BY id ASC")
    suspend fun getAllInvoices(): List<InvoiceEntity>

    @Query("SELECT * FROM invoice_items ORDER BY id ASC")
    suspend fun getAllInvoiceItems(): List<InvoiceItemEntity>

    @Transaction
    @Query("SELECT * FROM invoices WHERE id = :id")
    suspend fun getWithDetails(id: Long): InvoiceWithDetails?

    @Query("SELECT * FROM invoices WHERE id = :id")
    suspend fun getById(id: Long): InvoiceEntity?

    @Query("SELECT COUNT(*) FROM invoices")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM invoices WHERE customerId = :customerId")
    suspend fun countByCustomerId(customerId: Long): Int

    @Query("SELECT COUNT(*) FROM invoices WHERE devisId = :devisId")
    suspend fun countByDevisId(devisId: Long): Int

    @Query("SELECT COUNT(*) FROM invoice_items WHERE productId = :productId")
    suspend fun countItemsByProductId(productId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: InvoiceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllInvoices(list: List<InvoiceEntity>)

    @Update
    suspend fun updateInvoice(invoice: InvoiceEntity)

    @Delete
    suspend fun deleteInvoice(invoice: InvoiceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<InvoiceItemEntity>)

    @Query("DELETE FROM invoice_items WHERE invoiceId = :invoiceId")
    suspend fun deleteItemsByInvoiceId(invoiceId: Long)

    @Query("DELETE FROM invoices")
    suspend fun deleteAll()
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments ORDER BY paymentDate DESC, id DESC")
    fun observeAll(): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments ORDER BY id ASC")
    suspend fun getAll(): List<PaymentEntity>

    @Query("SELECT * FROM payments WHERE invoiceId = :invoiceId ORDER BY paymentDate DESC")
    suspend fun getByInvoiceId(invoiceId: Long): List<PaymentEntity>

    @Query("SELECT COUNT(*) FROM payments WHERE invoiceId = :invoiceId")
    suspend fun countByInvoiceId(invoiceId: Long): Int

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM payments WHERE invoiceId = :invoiceId")
    suspend fun sumByInvoiceId(invoiceId: Long): Double

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(payment: PaymentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(payments: List<PaymentEntity>)

    @Delete
    suspend fun delete(payment: PaymentEntity)

    @Query("DELETE FROM payments")
    suspend fun deleteAll()
}

@Dao
interface WorkTaskDao {
    @Query("SELECT * FROM work_tasks ORDER BY scheduledEpochDay ASC, startHour ASC")
    fun observeAll(): Flow<List<WorkTaskEntity>>

    @Query("SELECT * FROM work_tasks ORDER BY id ASC")
    suspend fun getAll(): List<WorkTaskEntity>

    @Query("SELECT * FROM work_tasks WHERE scheduledEpochDay BETWEEN :startEpochDay AND :endEpochDay ORDER BY scheduledEpochDay ASC, startHour ASC")
    fun observeWeek(startEpochDay: Long, endEpochDay: Long): Flow<List<WorkTaskEntity>>

    @Query("SELECT COUNT(*) FROM work_tasks WHERE customerId = :customerId")
    suspend fun countByCustomerId(customerId: Long): Int

    @Query("SELECT COUNT(*) FROM work_tasks WHERE devisId = :devisId")
    suspend fun countByDevisId(devisId: Long): Int

    @Query("SELECT COUNT(*) FROM work_tasks WHERE invoiceId = :invoiceId")
    suspend fun countByInvoiceId(invoiceId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: WorkTaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<WorkTaskEntity>)

    @Update
    suspend fun update(task: WorkTaskEntity)

    @Delete
    suspend fun delete(task: WorkTaskEntity)

    @Query("DELETE FROM work_tasks")
    suspend fun deleteAll()
}

@Dao
interface PurchaseOrderDao {
    @Transaction
    @Query("SELECT * FROM purchase_orders ORDER BY orderDate DESC, id DESC")
    fun observeAllWithItems(): Flow<List<PurchaseOrderWithItems>>

    @Query("SELECT * FROM purchase_orders ORDER BY id ASC")
    suspend fun getAllOrders(): List<PurchaseOrderEntity>

    @Query("SELECT * FROM purchase_order_items ORDER BY id ASC")
    suspend fun getAllOrderItems(): List<PurchaseOrderItemEntity>

    @Query("SELECT COUNT(*) FROM purchase_orders")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM purchase_orders WHERE vendorId = :vendorId")
    suspend fun countByVendorId(vendorId: Long): Int

    @Query("SELECT COUNT(*) FROM purchase_order_items WHERE productId = :productId")
    suspend fun countItemsByProductId(productId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: PurchaseOrderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllOrders(list: List<PurchaseOrderEntity>)

    @Update
    suspend fun updateOrder(order: PurchaseOrderEntity)

    @Delete
    suspend fun deleteOrder(order: PurchaseOrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<PurchaseOrderItemEntity>)

    @Query("DELETE FROM purchase_order_items WHERE purchaseOrderId = :orderId")
    suspend fun deleteItemsByOrderId(orderId: Long)

    @Query("DELETE FROM purchase_orders")
    suspend fun deleteAll()
}

@Dao
interface DeliveryNoteDao {
    @Transaction
    @Query("SELECT * FROM delivery_notes ORDER BY deliveryDate DESC, id DESC")
    fun observeAllWithItems(): Flow<List<DeliveryNoteWithItems>>

    @Query("SELECT * FROM delivery_notes ORDER BY id ASC")
    suspend fun getAllDeliveryNotes(): List<DeliveryNoteEntity>

    @Query("SELECT * FROM delivery_note_items ORDER BY id ASC")
    suspend fun getAllDeliveryNoteItems(): List<DeliveryNoteItemEntity>

    @Query("SELECT COUNT(*) FROM delivery_notes")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM delivery_notes WHERE customerId = :customerId")
    suspend fun countByCustomerId(customerId: Long): Int

    @Query("SELECT COUNT(*) FROM delivery_notes WHERE devisId = :devisId")
    suspend fun countByDevisId(devisId: Long): Int

    @Query("SELECT COUNT(*) FROM delivery_notes WHERE invoiceId = :invoiceId")
    suspend fun countByInvoiceId(invoiceId: Long): Int

    @Query("SELECT COUNT(*) FROM delivery_note_items WHERE productId = :productId")
    suspend fun countItemsByProductId(productId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeliveryNote(note: DeliveryNoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllDeliveryNotes(list: List<DeliveryNoteEntity>)

    @Update
    suspend fun updateDeliveryNote(note: DeliveryNoteEntity)

    @Delete
    suspend fun deleteDeliveryNote(note: DeliveryNoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<DeliveryNoteItemEntity>)

    @Query("DELETE FROM delivery_note_items WHERE deliveryNoteId = :deliveryNoteId")
    suspend fun deleteItemsByDeliveryNoteId(deliveryNoteId: Long)

    @Query("DELETE FROM delivery_notes")
    suspend fun deleteAll()
}
