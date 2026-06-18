<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useInvestorStore } from '@/stores/investor'
import api from '@/api/api'

import Card from 'primevue/card'
import Select from 'primevue/select'
import InputNumber from 'primevue/inputnumber'
import Button from 'primevue/button'
import Message from 'primevue/message'
import ProgressSpinner from 'primevue/progressspinner'
import { useToast } from 'primevue/usetoast'

const investorStore = useInvestorStore()
const toast = useToast()
const router = useRouter()

// Form state
const selectedProduct = ref(null)
const amount = ref(null)
const submitting = ref(false)

// Server-side error message (e.g. business rule violation from backend)
const serverError = ref(null)

onMounted(async () => {
  if (!investorStore.investor) {
    await investorStore.fetchInvestor()
  }
})

/**
 * Options for the product dropdown - maps each product
 * to a label showing name, type, and current balance.
 */
const productOptions = computed(() => {
  if (!investorStore.investor) return []
  return investorStore.investor.products.map(p => ({
    ...p,
    label: `${p.productName} (${p.productType}) - ${formatCurrency(p.currentBalance)}`,
  }))
})

/**
 * The maximum allowed withdrawal for the currently selected
 * product (90% of current balance).
 */
const maxAllowed = computed(() => {
  return selectedProduct.value ? selectedProduct.value.maximumWithdrawalAmount : 0
})

/**
 * FRONTEND VALIDATION
 * Returns an error message string if invalid, null if valid.
 */
const validationError = computed(() => {
  if (!selectedProduct.value) return null
  if (amount.value === null || amount.value === undefined) return null

  if (amount.value <= 0) {
    return 'Withdrawal amount must be greater than zero.'
  }

  if (amount.value > selectedProduct.value.currentBalance) {
    return `Amount exceeds current balance of ${formatCurrency(selectedProduct.value.currentBalance)}.`
  }

  if (amount.value > maxAllowed.value) {
    return `Amount exceeds the maximum withdrawal of ${formatCurrency(maxAllowed.value)} (90% of balance).`
  }

  if (selectedProduct.value.productType === 'RETIREMENT' && investorStore.investor.age <= 65) {
    return `Retirement withdrawals are only permitted for investors over the age of 65. Current age: ${investorStore.investor.age}.`
  }

  return null
})

/**
 * Form is only submittable when a product is selected,
 * an amount has been entered, and no validation errors exist.
 */
const isFormValid = computed(() => {
  return selectedProduct.value !== null
    && amount.value !== null
    && amount.value > 0
    && validationError.value === null
})

function formatCurrency(value) {
  return new Intl.NumberFormat('en-ZA', {
    style: 'currency',
    currency: 'ZAR',
  }).format(value)
}

/**
 * Submits the withdrawal request to the backend.
 */
async function submitWithdrawal() {
  submitting.value = true
  serverError.value = null

  try {
    const response = await api.createWithdrawal({
      productId: selectedProduct.value.id,
      amount: amount.value,
    })

    toast.add({
      severity: 'success',
      summary: 'Withdrawal Approved',
      detail: `Successfully withdrew ${formatCurrency(response.data.amount)} from ${selectedProduct.value.productName}.`,
      life: 5000,
    })

    // Refresh investor data so dashboard reflects new balance
    await investorStore.refresh()

    // Reset form
    selectedProduct.value = null
    amount.value = null

    // Navigate to history to show the new withdrawal
    router.push('/history')

  } catch (err) {
    if (err.response?.data?.message) {
      serverError.value = err.response.data.message
    } else {
      serverError.value = 'An unexpected error occurred. Please try again.'
    }

    toast.add({
      severity: 'error',
      summary: 'Withdrawal Rejected',
      detail: serverError.value,
      life: 6000,
    })
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="withdraw-page">
    <h1>Submit Withdrawal</h1>

    <div v-if="investorStore.loading" class="loading-container">
      <ProgressSpinner />
    </div>

    <Card v-else class="withdraw-card">
      <template #content>
        <form @submit.prevent="submitWithdrawal" class="withdraw-form">

          <!-- Product selector -->
          <div class="form-field">
            <label for="product">Investment Product</label>
            <Select
              id="product"
              v-model="selectedProduct"
              :options="productOptions"
              optionLabel="label"
              placeholder="Select a product"
              class="full-width"
            />
          </div>

          <!-- Amount input -->
          <div class="form-field">
            <label for="amount">Withdrawal Amount (ZAR)</label>
            <InputNumber
              id="amount"
              v-model="amount"
              mode="currency"
              currency="ZAR"
              locale="en-ZA"
              :min="0"
              :disabled="!selectedProduct"
              class="full-width"
              :invalid="validationError !== null"
            />
            <small v-if="selectedProduct" class="hint-text">
              Maximum withdrawal: {{ formatCurrency(maxAllowed) }}
              (90% of {{ formatCurrency(selectedProduct.currentBalance) }})
            </small>
          </div>

          <!-- Frontend validation message -->
          <Message v-if="validationError" severity="warn" :closable="false">
            {{ validationError }}
          </Message>

          <!-- Backend/server error message -->
          <Message v-if="serverError" severity="error" :closable="false">
            {{ serverError }}
          </Message>

          <!-- Retirement age info banner -->
          <Message
            v-if="selectedProduct?.productType === 'RETIREMENT'"
            severity="info"
            :closable="false"
          >
            <i class="pi pi-info-circle"></i>
            Retirement product withdrawals require the investor to be over 65 years old.
            Current investor age: {{ investorStore.investor?.age }}.
          </Message>

          <Button
            type="submit"
            label="Submit Withdrawal"
            icon="pi pi-send"
            :disabled="!isFormValid || submitting"
            :loading="submitting"
            class="submit-button"
          />

        </form>
      </template>
    </Card>
  </div>
</template>

<style scoped>
.withdraw-page h1 {
  margin-bottom: 1.5rem;
}

.loading-container {
  display: flex;
  justify-content: center;
  padding: 3rem;
}

.withdraw-card {
  max-width: 500px;
}

.withdraw-form {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.form-field {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-field label {
  font-weight: 600;
  font-size: 0.9rem;
}

.full-width {
  width: 100%;
}

.hint-text {
  color: var(--p-text-muted-color);
}

.submit-button {
  margin-top: 0.5rem;
}
</style>