<script setup>
import { onMounted } from 'vue'
import { useInvestorStore } from '@/stores/investor'
import Card from 'primevue/card'
import ProgressSpinner from 'primevue/progressspinner'
import Message from 'primevue/message'
import Tag from 'primevue/tag'

const investorStore = useInvestorStore()

/**
 * Fetch the logged-in investor's data on mount.
 * Investor ID comes from the auth store — no hardcoded ID.
 */
onMounted(() => {
  investorStore.fetchInvestor()
})

/**
 * Formats a number as South African Rand currency.
 * e.g. 500000.00 -> "R 500,000.00"
 */
function formatCurrency(value) {
  return new Intl.NumberFormat('en-ZA', {
    style: 'currency',
    currency: 'ZAR',
  }).format(value)
}

/**
 * Returns a PrimeVue Tag severity based on product type.
 */
function getProductSeverity(productType) {
  return productType === 'RETIREMENT' ? 'info' : 'success'
}
</script>

<template>
  <div class="dashboard">
    <h1>Portfolio Dashboard</h1>

    <!-- Loading state -->
    <div v-if="investorStore.loading" class="loading-container">
      <ProgressSpinner />
      <p>Loading portfolio...</p>
    </div>

    <!-- Error state -->
    <Message v-else-if="investorStore.error" severity="error" :closable="false">
      {{ investorStore.error }}
    </Message>

    <!-- Loaded content -->
    <div v-else-if="investorStore.investor">

      <!-- Investor details card -->
      <Card class="investor-card">
        <template #title>
          <div class="investor-header">
            <i class="pi pi-user" style="font-size: 1.5rem;"></i>
            <span>{{ investorStore.investor.firstName }} {{ investorStore.investor.lastName }}</span>
          </div>
        </template>
        <template #content>
          <div class="investor-details">
            <div class="detail-item">
              <span class="detail-label">ID Number</span>
              <span class="detail-value">{{ investorStore.investor.idNumber }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">Email</span>
              <span class="detail-value">{{ investorStore.investor.email }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">Age</span>
              <span class="detail-value">{{ investorStore.investor.age }}</span>
            </div>
          </div>
        </template>
      </Card>

      <!-- Products grid -->
      <h2 class="products-heading">Investment Products</h2>
      <div class="products-grid">
        <Card
          v-for="product in investorStore.investor.products"
          :key="product.id"
          class="product-card"
        >
          <template #title>
            <div class="product-title">
              <span>{{ product.productName }}</span>
              <Tag
                :value="product.productType"
                :severity="getProductSeverity(product.productType)"
              />
            </div>
          </template>
          <template #content>
            <div class="product-balance">
              <span class="balance-label">Current Balance</span>
              <span class="balance-value">{{ formatCurrency(product.currentBalance) }}</span>
            </div>
            <div class="product-max-withdrawal">
              <span class="max-label">
                <i class="pi pi-info-circle"></i>
                Max Withdrawal (90%)
              </span>
              <span class="max-value">{{ formatCurrency(product.maximumWithdrawalAmount) }}</span>
            </div>
            <div v-if="product.productType === 'RETIREMENT'" class="age-notice">
              <i class="pi pi-lock"></i>
              <span>
                Retirement withdrawals require investor age &gt; 65
                ({{ investorStore.investor.age > 65 ? 'Eligible' : 'Not eligible' }})
              </span>
            </div>
          </template>
        </Card>
      </div>
    </div>
  </div>
</template>

<style scoped>
.dashboard h1 {
  margin-bottom: 1.5rem;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 3rem;
  gap: 1rem;
}

.investor-card {
  margin-bottom: 2rem;
}

.investor-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.investor-details {
  display: flex;
  flex-wrap: wrap;
  gap: 2rem;
}

.detail-item {
  display: flex;
  flex-direction: column;
}

.detail-label {
  font-size: 0.85rem;
  color: var(--p-text-muted-color);
  margin-bottom: 0.25rem;
}

.detail-value {
  font-weight: 600;
  font-size: 1.05rem;
}

.products-heading {
  margin-bottom: 1rem;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 1.5rem;
}

.product-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-balance,
.product-max-withdrawal {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.5rem 0;
}

.product-balance {
  border-bottom: 1px solid var(--p-content-border-color);
}

.balance-label,
.max-label {
  font-size: 0.9rem;
  color: var(--p-text-muted-color);
}

.max-label {
  display: flex;
  align-items: center;
  gap: 0.35rem;
}

.balance-value {
  font-size: 1.2rem;
  font-weight: 700;
  color: var(--p-primary-color);
}

.max-value {
  font-weight: 600;
}

.age-notice {
  margin-top: 0.75rem;
  padding: 0.5rem;
  background-color: var(--p-yellow-50);
  border-radius: 6px;
  font-size: 0.85rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: var(--p-yellow-800);
}
</style>