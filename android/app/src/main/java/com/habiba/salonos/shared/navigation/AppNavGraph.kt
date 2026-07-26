package com.habiba.salonos.shared.navigation

import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.habiba.salonos.SalonOSApplication
import com.habiba.salonos.appointments.presentation.AppointmentMvpViewModel
import com.habiba.salonos.appointments.presentation.create.CreateAppointmentScreen
import com.habiba.salonos.appointments.presentation.list.TodayAppointmentsScreen
import com.habiba.salonos.bluetooth.ui.BluetoothScreen
import com.habiba.salonos.catalog.domain.model.CatalogItemType
import com.habiba.salonos.catalog.presentation.CatalogMvpScreen
import com.habiba.salonos.catalog.presentation.CatalogViewModel
import com.habiba.salonos.customers.presentation.add.*
import com.habiba.salonos.customers.presentation.detail.*
import com.habiba.salonos.customers.presentation.edit.*
import com.habiba.salonos.customers.presentation.list.*
import com.habiba.salonos.invoices.presentation.create.*
import com.habiba.salonos.invoices.presentation.detail.*
import com.habiba.salonos.invoices.presentation.list.*
import com.habiba.salonos.payments.presentation.create.*
import com.habiba.salonos.payments.presentation.detail.*
import com.habiba.salonos.printer.receipt.*
import com.habiba.salonos.printer.ui.ConnectedPrinterScreen
import com.habiba.salonos.settings.presentation.*
import com.habiba.salonos.staff.presentation.*
import com.habiba.salonos.sync.status.CloudAccountScreen
import com.habiba.salonos.sync.status.CloudAccountViewModel
import com.habiba.salonos.sync.status.SyncConflictListScreen
import com.habiba.salonos.sync.status.SyncConflictListViewModel
import com.habiba.salonos.sync.status.SyncStatusScreen
import com.habiba.salonos.sync.status.SyncStatusViewModel
import java.util.UUID

private fun <T : ViewModel> factory(create: () -> T): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST") override fun <R : ViewModel> create(modelClass: Class<R>): R = create() as R
}

@Composable fun AppNavGraph() {
    val backStack = rememberNavBackStack(Screen.Home)
    val app = LocalContext.current.applicationContext as SalonOSApplication
    val container = app.appContainer
    fun popBack(): Boolean = if (backStack.size > 1) {
        backStack.removeLastOrNull()
        true
    } else {
        false
    }
    fun back() {
        val fallback = (backStack.lastOrNull() as? Screen)?.let(NavigationBackPolicy::rootFallback)
        if (!popBack() && fallback != null) {
            backStack.add(fallback)
        }
    }
    fun connectedPrinterBack() { if (!popBack()) backStack.add(Screen.Printer) }
    NavDisplay(backStack = backStack, onBack = ::back, entryProvider = entryProvider {
        entry<Screen.Home> { HomeScreen(
            { backStack.add(Screen.Customers) }, { backStack.add(Screen.AddCustomer) }, { backStack.add(Screen.Appointments) }, { backStack.add(Screen.CreateAppointment) },
            { backStack.add(Screen.CatalogServices) }, { backStack.add(Screen.CatalogProducts) }, { backStack.add(Screen.CreateInvoice) },
            { backStack.add(Screen.ReceivePayment()) }, { backStack.add(Screen.Printer) },
            { backStack.add(Screen.StaffList) }, { backStack.add(Screen.StaffLogin) }, { backStack.add(Screen.SettingsHome) }, { backStack.add(Screen.SyncStatus) }) }
        entry<Screen.Customers> {
            val vm: CustomerListViewModel = viewModel(factory = factory { CustomerListViewModel(container.customerRepository) })
            val state by vm.uiState.collectAsStateWithLifecycle(); var query by remember { mutableStateOf("") }
            CustomerListScreen(state, query, { query = it; vm.onSearchQueryChanged(it) }, { backStack.add(Screen.AddCustomer) },
                { backStack.add(Screen.CustomerDetail(it.toString())) }, ::back)
        }
        entry<Screen.AddCustomer> {
            val vm: AddCustomerViewModel = viewModel(factory = factory { AddCustomerViewModel(container.customerRepository, container.staffRepository, container.syncContextProvider) }); val state by vm.uiState.collectAsStateWithLifecycle()
            AddCustomerScreen(state, vm::updateFirstName, vm::updateLastName, vm::updatePhone, vm::updateAlternatePhone, vm::updateEmail,
                vm::updateAddress, vm::updateNotes, vm::updateReferralSource, vm::saveCustomer, ::back, ::back)
        }
        entry<Screen.CustomerDetail> { key ->
            val id = UUID.fromString(key.customerId); val vm: CustomerDetailViewModel = viewModel(key = key.customerId, factory = factory { CustomerDetailViewModel(container.customerRepository) })
            val state by vm.uiState.collectAsStateWithLifecycle(); LaunchedEffect(id) { vm.loadCustomer(id) }
            CustomerDetailScreen(state.customer, state.isLoading, ::back, { backStack.add(Screen.EditCustomer(key.customerId)) })
        }
        entry<Screen.EditCustomer> { key ->
            val id = UUID.fromString(key.customerId); val vm: EditCustomerViewModel = viewModel(key = "edit-${key.customerId}", factory = factory { EditCustomerViewModel(container.customerRepository) })
            val state by vm.uiState.collectAsStateWithLifecycle(); LaunchedEffect(id) { vm.loadCustomer(id) }
            EditCustomerScreen(state, vm::updateFirstName, vm::updateLastName, vm::updatePhone, vm::updateAlternatePhone, vm::updateEmail,
                vm::updateAddress, vm::updateNotes, vm::updateReferralSource, vm::saveCustomer, ::back, ::back)
        }
        entry<Screen.Appointments> {
            val vm: AppointmentMvpViewModel = viewModel(factory = factory { AppointmentMvpViewModel(container.appointmentRepository, container.customerRepository, container.catalogRepository, container.staffRepository, container.settingsRepository, container.syncContextProvider) }); val state by vm.uiState.collectAsStateWithLifecycle()
            TodayAppointmentsScreen(state, { backStack.add(Screen.CreateAppointment) }, ::back)
        }
        entry<Screen.CreateAppointment> {
            val vm: AppointmentMvpViewModel = viewModel(factory = factory { AppointmentMvpViewModel(container.appointmentRepository, container.customerRepository, container.catalogRepository, container.staffRepository, container.settingsRepository, container.syncContextProvider) }); val state by vm.uiState.collectAsStateWithLifecycle()
            CreateAppointmentScreen(state, vm::selectCustomer, vm::selectService, vm::updateDate, vm::updateTime, vm::save, ::back, { vm.consumeSaved(); backStack.add(Screen.Appointments) })
        }
        entry<Screen.CatalogServices> { CatalogEntry(CatalogItemType.SERVICE, container, ::back) }
        entry<Screen.CatalogProducts> { CatalogEntry(CatalogItemType.PRODUCT, container, ::back) }
        entry<Screen.CreateInvoice> {
            val vm: CreateInvoiceViewModel = viewModel(factory = factory { CreateInvoiceViewModel(container.invoiceRepository, container.customerRepository, container.catalogRepository, container.appointmentRepository, staffRepository = container.staffRepository, settingsRepository = container.settingsRepository, syncContextProvider = container.syncContextProvider) }); val state by vm.uiState.collectAsStateWithLifecycle()
            CreateInvoiceScreen(state, vm::selectCustomer, vm::selectAppointment, vm::selectCatalogItem, vm::updateQuantity, vm::create, ::back,
                { vm.consumeCreatedInvoice(); backStack.add(Screen.InvoiceDetail(it.toString())) })
        }
        entry<Screen.InvoiceDetail> { key ->
            val id = UUID.fromString(key.invoiceId); val vm: InvoiceDetailViewModel = viewModel(key = key.invoiceId, factory = factory { InvoiceDetailViewModel(container.invoiceRepository, id) }); val state by vm.uiState.collectAsStateWithLifecycle()
            InvoiceDetailScreen(state, { backStack.add(Screen.ReceivePayment(key.invoiceId)) }, ::back)
        }
        entry<Screen.ReceivePayment> { key ->
            if (key.invoiceId == null) {
                val vm: InvoiceListViewModel = viewModel(factory = factory { InvoiceListViewModel(container.invoiceRepository) }); val state by vm.uiState.collectAsStateWithLifecycle()
                InvoiceListScreen(state, { backStack.add(Screen.ReceivePayment(it.toString())) }, ::back)
            } else {
                val id = UUID.fromString(key.invoiceId); val vm: CreatePaymentViewModel = viewModel(key = key.invoiceId, factory = factory { CreatePaymentViewModel(id, container.invoiceRepository, container.paymentRepository, staffRepository = container.staffRepository) }); val state by vm.uiState.collectAsStateWithLifecycle()
                ReceivePaymentScreen(state, vm::updateAmount, vm::selectMethod, vm::post, ::back, { vm.consumePostedPayment(); backStack.add(Screen.PaymentDetail(it)) })
            }
        }
        entry<Screen.PaymentDetail> { key ->
            val vm: PaymentDetailViewModel = viewModel(key = key.paymentId, factory = factory { PaymentDetailViewModel(container.paymentRepository, key.paymentId) }); val state by vm.uiState.collectAsStateWithLifecycle()
            PaymentDetailScreen(state, { backStack.add(Screen.ReceiptPreview(key.paymentId)) }, ::back)
        }
        entry<Screen.ReceiptPreview> { key ->
            val vm: ReceiptPreviewViewModel = viewModel(key = key.paymentId, factory = factory { ReceiptPreviewViewModel(key.paymentId, container.paymentRepository, container.invoiceRepository, container.receiptGenerator, container.printerService, settingsRepository = container.settingsRepository) }); val state by vm.uiState.collectAsStateWithLifecycle()
            ReceiptPreviewScreen(state, vm::print, { backStack.add(Screen.Printer) }, ::back)
        }
        entry<Screen.Printer> { BluetoothScreen(Modifier.safeDrawingPadding()) { mac, name -> backStack.add(Screen.ConnectedPrinter(mac, name)) } }
        entry<Screen.ConnectedPrinter> { key -> ConnectedPrinterScreen(key.macAddress, key.printerName, Modifier.safeDrawingPadding(), ::connectedPrinterBack) }
        entry<Screen.StaffLogin> {
            val vm: StaffLoginViewModel = viewModel(factory = factory { StaffLoginViewModel(container.staffRepository) }); val state by vm.uiState.collectAsStateWithLifecycle()
            StaffLoginScreen(state, vm::updateEmployeeNumber, vm::login, { backStack.add(Screen.StaffSetup) }, ::back)
        }
        entry<Screen.StaffSetup> {
            val vm: FirstOwnerSetupViewModel = viewModel(factory = factory { FirstOwnerSetupViewModel(container.staffRepository) }); val state by vm.uiState.collectAsStateWithLifecycle()
            FirstOwnerSetupScreen(state, vm::updateFirstName, vm::updateLastName, vm::setup, ::back)
        }
        entry<Screen.StaffList> {
            val vm: StaffListViewModel = viewModel(factory = factory { StaffListViewModel(container.staffRepository) }); val state by vm.uiState.collectAsStateWithLifecycle()
            StaffListScreen(state, { backStack.add(Screen.EditStaff()) }, { backStack.add(Screen.Roles) }, { backStack.add(Screen.ActiveSession) }, { backStack.add(Screen.StaffDetail(it)) }, ::back)
        }
        entry<Screen.StaffDetail> { key ->
            val staffId = UUID.fromString(key.staffId)
            val vm: StaffListViewModel = viewModel(factory = factory { StaffListViewModel(container.staffRepository) }); val state by vm.uiState.collectAsStateWithLifecycle()
            val staff = state.staff.firstOrNull { it.id == staffId }
            StaffDetailScreen(staff, state.roles.firstOrNull { it.id == staff?.roleId }, { backStack.add(Screen.EditStaff(key.staffId)) }, ::back)
        }
        entry<Screen.EditStaff> {
            val vm: EditStaffViewModel = viewModel(factory = factory { EditStaffViewModel(container.staffRepository, container.syncContextProvider) }); val state by vm.uiState.collectAsStateWithLifecycle()
            EditStaffScreen(state, vm::updateFirstName, vm::updateLastName, vm::updateEmployeeNumber, vm::updatePhone, vm::updateEmail, vm::selectRole, vm::create, ::back)
        }
        entry<Screen.Roles> {
            val vm: RoleListViewModel = viewModel(factory = factory { RoleListViewModel(container.staffRepository, container.syncContextProvider) }); val state by vm.uiState.collectAsStateWithLifecycle()
            RoleListScreen(state, vm::seedDefaultRoles, { backStack.add(Screen.RoleDetail(it)) }, { backStack.add(Screen.PermissionMatrix) }, ::back)
        }
        entry<Screen.RoleDetail> { key ->
            val vm: RoleListViewModel = viewModel(factory = factory { RoleListViewModel(container.staffRepository, container.syncContextProvider) }); val state by vm.uiState.collectAsStateWithLifecycle()
            RoleDetailScreen(state.roles.firstOrNull { it.id.toString() == key.roleId }, ::back)
        }
        entry<Screen.PermissionMatrix> {
            val vm: RoleListViewModel = viewModel(factory = factory { RoleListViewModel(container.staffRepository, container.syncContextProvider) }); val state by vm.uiState.collectAsStateWithLifecycle()
            PermissionMatrixScreen(state.roles, ::back)
        }
        entry<Screen.ActiveSession> {
            val vm: ActiveSessionViewModel = viewModel(factory = factory { ActiveSessionViewModel(container.staffRepository) }); val session by vm.uiState.collectAsStateWithLifecycle()
            ActiveSessionScreen(session?.let { "Staff ${it.staffId} signed in on ${it.deviceId} at ${it.startedAt}" } ?: "No active local staff session.", ::back)
        }
        entry<Screen.SettingsHome> {
            val vm: SettingsHomeViewModel = viewModel(factory = factory { SettingsHomeViewModel(container.settingsRepository) }); val state by vm.uiState.collectAsStateWithLifecycle()
            SettingsHomeScreen(state, { backStack.add(Screen.BusinessProfile) }, { backStack.add(Screen.Branches) }, { backStack.add(Screen.BusinessHours) }, { backStack.add(Screen.ReceiptSettings) }, { backStack.add(Screen.InvoiceSettings) }, { backStack.add(Screen.AppointmentSettings) }, { backStack.add(Screen.TaxSettings) }, { backStack.add(Screen.DeviceSettings) }, ::back)
        }
        entry<Screen.SyncStatus> {
            val vm: SyncStatusViewModel = viewModel(factory = factory { SyncStatusViewModel(container.syncStatusRepository) }); val state by vm.state.collectAsStateWithLifecycle()
            SyncStatusScreen(state, vm::syncNow, { backStack.add(Screen.CloudAccount) }, { backStack.add(Screen.SyncConflicts) }, ::back)
        }
        entry<Screen.CloudAccount> {
            val vm: CloudAccountViewModel = viewModel(factory = factory { CloudAccountViewModel(container.cloudAuthRepository, container.cloudTenantContextRepository) }); val state by vm.state.collectAsStateWithLifecycle()
            CloudAccountScreen(state, vm::updateEmail, vm::updatePassword, vm::signIn, vm::signOut, vm::testCloudConnection, ::back)
        }
        entry<Screen.SyncConflicts> {
            val vm: SyncConflictListViewModel = viewModel(factory = factory { SyncConflictListViewModel(container.syncStatusRepository) }); val conflicts by vm.conflicts.collectAsStateWithLifecycle(emptyList())
            SyncConflictListScreen(conflicts, vm::keepLocal, vm::keepRemote, ::back)
        }
        entry<Screen.BusinessProfile> {
            val vm: BusinessProfileViewModel = viewModel(factory = factory { BusinessProfileViewModel(container.settingsRepository, container.staffRepository) }); val state by vm.uiState.collectAsStateWithLifecycle()
            BusinessProfileScreen(state, vm::updateName, vm::updatePhone, vm::updateEmail, vm::save, ::back)
        }
        entry<Screen.Branches> {
            val vm: BranchListViewModel = viewModel(factory = factory { BranchListViewModel(container.settingsRepository) }); val state by vm.uiState.collectAsStateWithLifecycle()
            BranchListScreen(state, { backStack.add(Screen.BranchDetail(it)) }, { backStack.add(Screen.EditBranch()) }, ::back)
        }
        entry<Screen.BranchDetail> { key ->
            val vm: BranchListViewModel = viewModel(factory = factory { BranchListViewModel(container.settingsRepository) }); val state by vm.uiState.collectAsStateWithLifecycle()
            BranchDetailScreen(state.branches.firstOrNull { it.id.toString() == key.branchId }, { backStack.add(Screen.EditBranch(key.branchId)) }, ::back)
        }
        entry<Screen.EditBranch> { key ->
            val vm: BranchEditViewModel = viewModel(key = key.branchId ?: "new-branch", factory = factory { BranchEditViewModel(container.settingsRepository, container.staffRepository, container.syncContextProvider) }); val state by vm.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(key.branchId) { vm.load(key.branchId) }
            EditBranchScreen(state, vm::updateCode, vm::updateName, vm::updatePhone, vm::updateCity, vm::save, ::back)
        }
        entry<Screen.BusinessHours> { SettingsSnapshotEntry(container) { snapshot, error, _ -> BusinessHoursScreen(snapshot, error, ::back) } }
        entry<Screen.ReceiptSettings> { SettingsSnapshotEntry(container) { snapshot, error, vm -> ReceiptSettingsScreen(snapshot, error, vm::saveReceipt, ::back) } }
        entry<Screen.InvoiceSettings> { SettingsSnapshotEntry(container) { snapshot, error, vm -> InvoiceSettingsScreen(snapshot, error, vm::saveInvoice, ::back) } }
        entry<Screen.AppointmentSettings> { SettingsSnapshotEntry(container) { snapshot, error, vm -> AppointmentSettingsScreen(snapshot, error, vm::saveAppointment, ::back) } }
        entry<Screen.TaxSettings> { SettingsSnapshotEntry(container) { snapshot, error, vm -> TaxSettingsScreen(snapshot, error, vm::saveTax, ::back) } }
        entry<Screen.DeviceSettings> { SettingsSnapshotEntry(container) { snapshot, error, vm -> DeviceSettingsScreen(snapshot, error, vm::saveDevice, ::back) } }
    })
}

@Composable private fun CatalogEntry(type: CatalogItemType, container: com.habiba.salonos.shared.di.AppContainer, onBack: () -> Unit) {
    val vm: CatalogViewModel = viewModel(key = type.name, factory = factory { CatalogViewModel(container.catalogRepository, container.staffRepository, container.syncContextProvider) }); val state by vm.uiState.collectAsStateWithLifecycle()
    CatalogMvpScreen(type, state, vm::updateName, vm::updatePrice, vm::updateDuration, vm::updateInitialStock, { vm.create(type) }, onBack)
}

@Composable private fun SettingsSnapshotEntry(
    container: com.habiba.salonos.shared.di.AppContainer,
    content: @Composable (
        com.habiba.salonos.settings.domain.model.BranchSettingsSnapshot?,
        String?,
        BranchSettingsViewModel
    ) -> Unit
) {
    val vm: BranchSettingsViewModel = viewModel(factory = factory { BranchSettingsViewModel(container.settingsRepository, container.staffRepository, container.syncContextProvider) })
    val snapshot by vm.snapshot.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    content(snapshot, error, vm)
}
