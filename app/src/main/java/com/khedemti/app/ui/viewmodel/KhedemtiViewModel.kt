package com.khedemti.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.khedemti.app.data.entity.CompanyProfileEntity
import com.khedemti.app.data.entity.CustomerEntity
import com.khedemti.app.data.entity.DevisEntity
import com.khedemti.app.data.entity.DevisItemEntity
import com.khedemti.app.data.entity.DevisWithItems
import com.khedemti.app.data.entity.InvoiceEntity
import com.khedemti.app.data.entity.InvoiceItemEntity
import com.khedemti.app.data.entity.InvoiceWithDetails
import com.khedemti.app.data.entity.PaymentEntity
import com.khedemti.app.data.entity.ProductEntity
import com.khedemti.app.data.entity.ProductPurchaseEntity
import com.khedemti.app.data.entity.VendorEntity
import com.khedemti.app.data.entity.WorkTaskEntity
import com.khedemti.app.data.repository.KhedemtiRepository
import com.khedemti.app.ui.i18n.AppLanguage
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class KhedemtiUiState(
    val company: CompanyProfileEntity = CompanyProfileEntity(),
    val language: AppLanguage = AppLanguage.FR,
    val vendors: List<VendorEntity> = emptyList(),
    val customers: List<CustomerEntity> = emptyList(),
    val products: List<ProductEntity> = emptyList(),
    val purchases: List<ProductPurchaseEntity> = emptyList(),
    val devisList: List<DevisWithItems> = emptyList(),
    val invoices: List<InvoiceWithDetails> = emptyList(),
    val payments: List<PaymentEntity> = emptyList(),
    val tasks: List<WorkTaskEntity> = emptyList()
)

class KhedemtiViewModel(private val repo: KhedemtiRepository) : ViewModel() {

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
    }

    private val coreDirectoryFlow = combine(
        repo.companyProfile,
        repo.vendors,
        repo.customers,
        repo.products,
        repo.purchases
    ) { company, vendors, customers, products, purchases ->
        DirectoryBundle(company, vendors, customers, products, purchases)
    }

    private val operationsFlow = combine(
        repo.devisList,
        repo.invoices,
        repo.payments,
        repo.tasks
    ) { devis, invoices, payments, tasks ->
        OperationsBundle(devis, invoices, payments, tasks)
    }

    val uiState: StateFlow<KhedemtiUiState> = combine(coreDirectoryFlow, operationsFlow) { dir, ops ->
        KhedemtiUiState(
            company = dir.company,
            language = AppLanguage.fromCode(dir.company.languageCode),
            vendors = dir.vendors,
            customers = dir.customers,
            products = dir.products,
            purchases = dir.purchases,
            devisList = ops.devis,
            invoices = ops.invoices,
            payments = ops.payments,
            tasks = ops.tasks
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = KhedemtiUiState()
    )

    // Company & Language
    fun saveCompanyProfile(profile: CompanyProfileEntity) = viewModelScope.launch {
        repo.saveCompanyProfile(profile)
    }

    fun setLanguage(language: AppLanguage) = viewModelScope.launch {
        repo.updateLanguage(language.code)
    }

    // Vendors
    fun saveVendor(vendor: VendorEntity) = viewModelScope.launch { repo.saveVendor(vendor) }
    fun deleteVendor(vendor: VendorEntity) = viewModelScope.launch { repo.deleteVendor(vendor) }

    // Customers
    fun saveCustomer(customer: CustomerEntity) = viewModelScope.launch { repo.saveCustomer(customer) }
    fun deleteCustomer(customer: CustomerEntity) = viewModelScope.launch { repo.deleteCustomer(customer) }

    // Products & Purchases
    fun saveProduct(product: ProductEntity) = viewModelScope.launch { repo.saveProduct(product) }
    fun deleteProduct(product: ProductEntity) = viewModelScope.launch { repo.deleteProduct(product) }

    fun savePurchase(purchase: ProductPurchaseEntity, addToStock: Boolean) = viewModelScope.launch {
        repo.savePurchase(purchase, addToStock)
    }

    fun deletePurchase(purchase: ProductPurchaseEntity) = viewModelScope.launch {
        repo.deletePurchase(purchase)
    }

    // Devis
    fun saveDevis(devis: DevisEntity, items: List<DevisItemEntity>) = viewModelScope.launch {
        repo.saveDevis(devis, items)
    }

    fun updateDevisStatus(devis: DevisEntity, status: String) = viewModelScope.launch {
        repo.updateDevisStatus(devis, status)
    }

    fun deleteDevis(devis: DevisEntity) = viewModelScope.launch {
        repo.deleteDevis(devis)
    }

    fun convertDevisToInvoice(devisWithItems: DevisWithItems, onConverted: () -> Unit = {}) =
        viewModelScope.launch {
            repo.convertDevisToInvoice(devisWithItems)
            onConverted()
        }

    // Invoices & Payments
    fun saveDirectInvoice(
        invoice: InvoiceEntity,
        items: List<InvoiceItemEntity>,
        laborHours: Double,
        laborRate: Double
    ) = viewModelScope.launch {
        repo.saveDirectInvoice(invoice, items, laborHours, laborRate)
    }

    fun deleteInvoice(invoice: InvoiceEntity) = viewModelScope.launch {
        repo.deleteInvoice(invoice)
    }

    fun addPayment(payment: PaymentEntity) = viewModelScope.launch {
        repo.addPayment(payment)
    }

    fun deletePayment(payment: PaymentEntity) = viewModelScope.launch {
        repo.deletePayment(payment)
    }

    // Tasks
    fun saveTask(task: WorkTaskEntity) = viewModelScope.launch { repo.saveTask(task) }

    fun replanTask(task: WorkTaskEntity, newDate: LocalDate, newStartHour: Int, markPostponed: Boolean = false) =
        viewModelScope.launch {
            repo.replanTask(task, newDate, newStartHour, markPostponed)
        }

    fun updateTaskStatus(task: WorkTaskEntity, status: String) = viewModelScope.launch {
        repo.updateTaskStatus(task, status)
    }

    fun deleteTask(task: WorkTaskEntity) = viewModelScope.launch { repo.deleteTask(task) }

    // Data reset
    fun loadDemoData() = viewModelScope.launch { repo.resetWithDemoData() }
    fun clearAllData() = viewModelScope.launch { repo.clearAllBusinessData() }

    private data class DirectoryBundle(
        val company: CompanyProfileEntity,
        val vendors: List<VendorEntity>,
        val customers: List<CustomerEntity>,
        val products: List<ProductEntity>,
        val purchases: List<ProductPurchaseEntity>
    )

    private data class OperationsBundle(
        val devis: List<DevisWithItems>,
        val invoices: List<InvoiceWithDetails>,
        val payments: List<PaymentEntity>,
        val tasks: List<WorkTaskEntity>
    )

    class Factory(private val repo: KhedemtiRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return KhedemtiViewModel(repo) as T
        }
    }
}
