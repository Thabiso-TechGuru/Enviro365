<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useInvestorStore } from '@/stores/investor'
import api from '@/api/api'

import Card from 'primevue/card'
import Select from 'primevue/select'
import DataTable from 'primevue/datatable'
import Column from 'primevue/column'
import Tag from 'primevue/tag'
import Button from 'primevue/button'
import ProgressSpinner from 'primevue/progressspinner'
import Message from 'primevue/message'
import { useToast } from 'primevue/usetoast'

const investorStore = useInvestorStore()
const toast = useToast()

// Selected product filter (null = show all products' withdrawals combined)
const selectedProduct = ref(null)

// Withdrawal history rows for the currently selected product
const history = ref([])
const loadingHistory = ref(false)
const historyError = ref(null)

// CSV export loading state
const exporting = ref(false)

onMounted(async () => {
  if (!investorStore.investor) {
    await investorStore.fetchInvestor(1)
  }

  // Default to the first product, if available
  if (investorStore.investor?.products?.length) {
    selectedProduct.value = investorStore.investor.products[0]
  }
})

/**
 * Dropdown options - one entry per investment product.
 */
const productOptions = computed(() => {
  if (!investorStore.investor) return []
  return investorStore.investor.products.map(p => ({
    ...p,
    label: `${p.productName} (${p.productType})`,
  }))
})

/**
 * Whenever the selected product changes, fetch its
 * withdrawal history from the backend.
 */
watch(selectedProduct, async (product) => {
  if (!product) {
    history.value = []
    return
  }

  loadingHistory.value = true
  historyError.value = null

  try {
    const response = await api.getWithdrawalHistory(product.id)
    history.value = response.data
  } catch (err) {
    historyError.value = err.response?.data?.message || 'Failed to load withdrawal history'
    history.value = []
  } finally {
    loadingHistory.value = false
  }
}, { immediate: true })
/**
 * When the active investor changes, reset to that investor's
 * first product so the history table reflects the new investor.
 */
watch(() => investorStore.investor, (newInvestor) => {
  if (newInvestor?.products?.length) {
    selectedProduct.value = newInvestor.products[0]
  } else {
    selectedProduct.value = null
  }
})
function formatCurrency(value) {
  return new Intl.NumberFormat('en-ZA', {
    style: 'currency',
    currency: 'ZAR',
  }).format(value)
}

/**
 * Formats an ISO date string into a readable date + time.
 */
function formatDate(dateString) {
  return new Intl.DateTimeFormat('en-ZA', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  }).format(new Date(dateString))
}

/**
 * Maps withdrawal status to a PrimeVue Tag severity colour.
 */
function getStatusSeverity(status) {
  switch (status) {
    case 'APPROVED': return 'success'
    case 'REJECTED': return 'danger'
    case 'PENDING': return 'warn'
    default: return 'info'
  }
}

/**
 * Downloads a CSV export of withdrawals.
 *
 * If a product is selected, exports only that product's
 * withdrawals; otherwise exports all withdrawals.
 *
 * Satisfies the mandatory requirement:
 *   "Export CSV statements with filtering"
 *   "CSV download button"
 */
async function downloadCsv() {
  exporting.value = true

  try {
    const filters = {}
    if (selectedProduct.value) {
      filters.productId = selectedProduct.value.id
    }

    const response = await api.exportWithdrawalsCsv(filters)

    // Create a temporary download link for the returned blob
    const url = window.URL.createObjectURL(new Blob([response.data], { type: 'text/csv' }))
    const link = document.createElement('a')
    link.href = url

    const filename = selectedProduct.value
      ? `withdrawal_statement_${selectedProduct.value.productName.replace(/\s+/g, '_')}.csv`
      : 'withdrawal_statement_all.csv'

    link.setAttribute('download', filename)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)

    toast.add({
      severity: 'success',
      summary: 'Export Successful',
      detail: 'Your CSV statement has been downloaded.',
      life: 4000,
    })

  } catch (err) {
    toast.add({
      severity: 'error',
      summary: 'Export Failed',
      detail: err.response?.data?.message || 'Could not generate CSV export.',
      life: 5000,
    })
  } finally {
    exporting.value = false
  }
}

</script>

<template>
  <div class="history-page">
    <h1>Withdrawal History</h1>

    <div v-if="investorStore.loading" class="loading-container">
      <ProgressSpinner />
    </div>

    <Card v-else class="history-card">
      <template #content>

        <!-- Filters and export -->
        <div class="toolbar">
          <div class="filter-field">
            <label for="product-filter">Filter by Product</label>
            <Select
              id="product-filter"
              v-model="selectedProduct"
              :options="productOptions"
              optionLabel="label"
              placeholder="Select a product"
              class="product-filter"
            />
          </div>

          <Button
            label="Export CSV"
            icon="pi pi-download"
            severity="secondary"
            :loading="exporting"
            @click="downloadCsv"
          />
        </div>

        <!-- Error state -->
        <Message v-if="historyError" severity="error" :closable="false">
          {{ historyError }}
        </Message>

        <!-- Loading history -->
        <div v-else-if="loadingHistory" class="loading-container">
          <ProgressSpinner />
        </div>

        <!-- Empty state -->
        <div v-else-if="history.length === 0" class="empty-state">
          <i class="pi pi-inbox empty-icon"></i>
          <p>No withdrawal history found for this product.</p>
        </div>

        <!-- History table -->
        <DataTable v-else :value="history" stripedRows responsiveLayout="scroll">
          <Column field="id" header="ID" style="width: 60px"></Column>
          <Column field="productName" header="Product"></Column>
          <Column field="amount" header="Amount">
            <template #body="slotProps">
              {{ formatCurrency(slotProps.data.amount) }}
            </template>
          </Column>
          <Column field="status" header="Status">
            <template #body="slotProps">
              <Tag
                :value="slotProps.data.status"
                :severity="getStatusSeverity(slotProps.data.status)"
              />
            </template>
          </Column>
          <Column field="createdAt" header="Date Submitted">
            <template #body="slotProps">
              {{ formatDate(slotProps.data.createdAt) }}
            </template>
          </Column>
          <Column field="note" header="Note"></Column>
        </DataTable>

      </template>
    </Card>
  </div>
</template>

<style scoped>
.history-page h1 {
  margin-bottom: 1.5rem;
}

.loading-container {
  display: flex;
  justify-content: center;
  padding: 3rem;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 1.5rem;
  gap: 1rem;
  flex-wrap: wrap;
}

.filter-field {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.filter-field label {
  font-weight: 600;
  font-size: 0.9rem;
}

.product-filter {
  min-width: 280px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 3rem;
  color: var(--p-text-muted-color);
}

.empty-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}
</style>