import { defineStore } from 'pinia'
import { ref } from 'vue'
import api from '@/api/api'
import { useAuthStore } from '@/stores/auth'

export const useInvestorStore = defineStore('investor', () => {

  const investor = ref(null)
  const loading = ref(false)
  const error = ref(null)

  /**
   * Fetches the logged-in investor's data using the investorId
   * stored in the auth store after login.
   */
  async function fetchInvestor() {
    const authStore = useAuthStore()
    const investorId = authStore.investorId

    if (!investorId) {
      error.value = 'No investor session found. Please log in again.'
      return
    }

    loading.value = true
    error.value = null

    try {
      const response = await api.getInvestor(investorId)
      investor.value = response.data
    } catch (err) {
      error.value = err.response?.data?.message || 'Failed to load investor data'
    } finally {
      loading.value = false
    }
  }

  /**
   * Returns a specific product from the loaded investor's
   * portfolio by product ID.
   */
  function getProductById(productId) {
    if (!investor.value) return null
    return investor.value.products.find(p => p.id === Number(productId))
  }

  /**
   * Refreshes the currently loaded investor's data —
   * called after a successful withdrawal to update balances.
   */
  async function refresh() {
    await fetchInvestor()
  }

  return {
    investor,
    loading,
    error,
    fetchInvestor,
    getProductById,
    refresh,
  }
})