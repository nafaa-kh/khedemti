package com.khedemti.app.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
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
import com.khedemti.app.data.repository.DeleteResult
import com.khedemti.app.data.repository.KhedemtiRepository
import com.khedemti.app.ui.i18n.AppLanguage
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class KhedemtiUiState(
    val company: CompanyProfileEntity = CompanyProfileEntity(),
    val language: AppLanguage = AppLanguage.FR,
    val categories: List<CategoryEntity> = emptyList(),
    val vendors: List<VendorEntity> = emptyList(),
    val customers: List<CustomerEntity> = emptyList(),
    val products: List<ProductEntity> = emptyList(),
    val purchases: List<ProductPurchaseEntity> = emptyList(),
    val devisList: List<DevisWithItems> = emptyList(),
    val invoices: List<InvoiceWithDetails> = emptyList(),
    val payments: List<PaymentEntity> = emptyList(),
    val purchaseOrders: List<PurchaseOrderWithItems> = emptyList(),
    val deliveryNotes: List<DeliveryNoteWithItems> = emptyList(),
    val tasks: List<WorkTaskEntity> = emptyList()
)

class KhedemtiViewModel(private val repo: KhedemtiRepository) : ViewModel() {

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Log.e("KhedemtiViewModel", "Unhandled coroutine error", throwable)
    }

    private val _deleteBlockedEvent = MutableStateFlow<DeleteResult.Blocked?>(null)
    val deleteBlockedEvent: StateFlow<DeleteResult.Blocked?> = _deleteBlockedEvent.asStateFlow()

    fun clearDeleteBlockedEvent() {
        _deleteBlockedEvent.value = null
    }

    private fun safeLaunch(block: suspend () -> Unit) = viewModelScope.launch(exceptionHandler) {
        block()
    }

    init {
        safeLaunch {
            repo.ensureSeeded()
        }
    }

    private val coreDirectoryFlow = combine(
        repo.companyProfile,
        repo.categories,
        repo.vendors,
        repo.customers,
        repo.products
    ) { company, categories, vendors, customers, products ->
        DirectoryBundle(company, categories, vendors, customers, products)
    }

    private val billingFlow = combine(
        repo.purchases,
        repo.devisList,
        repo.invoices,
        repo.payments
    ) { purchases, devis, invoices, payments ->
        BillingBundle(purchases, devis, invoices, payments)
    }

    private val logisticsFlow = combine(
        repo.purchaseOrders,
        repo.deliveryNotes,
        repo.tasks
    ) { orders, bls, tasks ->
        LogisticsBundle(orders, bls, tasks)
    }

    val uiState: StateFlow<KhedemtiUiState> = combine(
        coreDirectoryFlow,
        billingFlow,
        logisticsFlow
    ) { dir, bill, log ->
        KhedemtiUiState(
            company = dir.company,
            language = AppLanguage.fromCode(dir.company.languageCode),
            categories = dir.categories,
            vendors = dir.vendors,
            customers = dir.customers,
            products = dir.products,
            purchases = bill.purchases,
            devisList = bill.devis,
            invoices = bill.invoices,
            payments = bill.payments,
            purchaseOrders = log.purchaseOrders,
            deliveryNotes = log.deliveryNotes,
            tasks = log.tasks
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = KhedemtiUiState()
    )

    private fun handleDeleteResult(result: DeleteResult) {
        if (result is DeleteResult.Blocked) {
            _deleteBlockedEvent.value = result
        }
    }

    // Company & Language
    fun saveCompanyProfile(profile: CompanyProfileEntity) = safeLaunch {
        repo.saveCompanyProfile(profile)
    }

    fun setLanguage(language: AppLanguage) = safeLaunch {
        repo.updateLanguage(language.code)
    }

    // Categories
    fun saveCategory(category: CategoryEntity) = safeLaunch { repo.saveCategory(category) }
    fun deleteCategory(category: CategoryEntity) = safeLaunch {
        handleDeleteResult(repo.deleteCategory(category))
    }

    // Vendors
    fun saveVendor(vendor: VendorEntity) = safeLaunch { repo.saveVendor(vendor) }
    fun deleteVendor(vendor: VendorEntity) = safeLaunch {
        handleDeleteResult(repo.deleteVendor(vendor))
    }

    // Customers
    fun saveCustomer(customer: CustomerEntity) = safeLaunch { repo.saveCustomer(customer) }
    fun deleteCustomer(customer: CustomerEntity) = safeLaunch {
        handleDeleteResult(repo.deleteCustomer(customer))
    }

    // Products & Purchases
    fun saveProduct(product: ProductEntity) = safeLaunch { repo.saveProduct(product) }
    fun deleteProduct(product: ProductEntity) = safeLaunch {
        handleDeleteResult(repo.deleteProduct(product))
    }

    fun savePurchase(purchase: ProductPurchaseEntity, addToStock: Boolean) = safeLaunch {
        repo.savePurchase(purchase, addToStock)
    }

    fun deletePurchase(purchase: ProductPurchaseEntity) = safeLaunch {
        repo.deletePurchase(purchase)
    }

    // Devis
    fun saveDevis(devis: DevisEntity, items: List<DevisItemEntity>) = safeLaunch {
        repo.saveDevis(devis, items)
    }

    fun updateDevisStatus(devis: DevisEntity, status: String) = safeLaunch {
        repo.updateDevisStatus(devis, status)
    }

    fun deleteDevis(devis: DevisEntity) = safeLaunch {
        handleDeleteResult(repo.deleteDevis(devis))
    }

    fun convertDevisToInvoice(devisWithItems: DevisWithItems, onConverted: () -> Unit = {}) =
        safeLaunch {
            repo.convertDevisToInvoice(devisWithItems)
            onConverted()
        }

    // Invoices & Payments
    fun saveDirectInvoice(
        invoice: InvoiceEntity,
        items: List<InvoiceItemEntity>,
        laborHours: Double,
        laborRate: Double
    ) = safeLaunch {
        repo.saveDirectInvoice(invoice, items, laborHours, laborRate)
    }

    fun deleteInvoice(invoice: InvoiceEntity) = safeLaunch {
        handleDeleteResult(repo.deleteInvoice(invoice))
    }

    fun addPayment(payment: PaymentEntity) = safeLaunch {
        repo.addPayment(payment)
    }

    fun deletePayment(payment: PaymentEntity) = safeLaunch {
        repo.deletePayment(payment)
    }

    // Purchase Orders (Bons de commande)
    fun savePurchaseOrder(order: PurchaseOrderEntity, items: List<PurchaseOrderItemEntity>) = safeLaunch {
        repo.savePurchaseOrder(order, items)
    }

    fun deletePurchaseOrder(order: PurchaseOrderEntity) = safeLaunch {
        repo.deletePurchaseOrder(order)
    }

    // Delivery Notes (Bons de livraison / BL)
    fun saveDeliveryNote(note: DeliveryNoteEntity, items: List<DeliveryNoteItemEntity>) = safeLaunch {
        repo.saveDeliveryNote(note, items)
    }

    fun createDeliveryNoteFromInvoice(invoiceWithDetails: InvoiceWithDetails, onCreated: () -> Unit = {}) =
        safeLaunch {
            repo.createDeliveryNoteFromInvoice(invoiceWithDetails)
            onCreated()
        }

    fun deleteDeliveryNote(note: DeliveryNoteEntity) = safeLaunch {
        repo.deleteDeliveryNote(note)
    }

    // Tasks
    fun saveTask(task: WorkTaskEntity) = safeLaunch { repo.saveTask(task) }

    fun replanTask(task: WorkTaskEntity, newDate: LocalDate, newStartHour: Int, markPostponed: Boolean = false) =
        safeLaunch {
            repo.replanTask(task, newDate, newStartHour, markPostponed)
        }

    fun updateTaskStatus(task: WorkTaskEntity, status: String) = safeLaunch {
        repo.updateTaskStatus(task, status)
    }

    fun deleteTask(task: WorkTaskEntity) = safeLaunch { repo.deleteTask(task) }

    // Data reset
    fun loadDemoData() = safeLaunch { repo.resetWithDemoData() }
    fun clearAllData() = safeLaunch { repo.clearAllBusinessData() }

    private data class DirectoryBundle(
        val company: CompanyProfileEntity,
        val categories: List<CategoryEntity>,
        val vendors: List<VendorEntity>,
        val customers: List<CustomerEntity>,
        val products: List<ProductEntity>
    )

    private data class BillingBundle(
        val purchases: List<ProductPurchaseEntity>,
        val devis: List<DevisWithItems>,
        val invoices: List<InvoiceWithDetails>,
        val payments: List<PaymentEntity>
    )

    private data class LogisticsBundle(
        val purchaseOrders: List<PurchaseOrderWithItems>,
        val deliveryNotes: List<DeliveryNoteWithItems>,
        val tasks: List<WorkTaskEntity>
    )

    class Factory(private val repo: KhedemtiRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return KhedemtiViewModel(repo) as T
        }
    }
}
