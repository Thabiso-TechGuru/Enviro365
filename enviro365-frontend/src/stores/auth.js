import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '@/api/api'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || null)
  const investorId = ref(localStorage.getItem('investorId') || null)
  const investorName = ref(localStorage.getItem('investorName') || null)

  const isAuthenticated = computed(() => !!token.value)

  async function login(email, password) {
    const response = await api.login(email, password)
    token.value = response.data.token
    investorId.value = response.data.investorId
    investorName.value = response.data.investorName

    localStorage.setItem('token', token.value)
    localStorage.setItem('investorId', String(investorId.value))
    localStorage.setItem('investorName', investorName.value)
  }

  function logout() {
    token.value = null
    investorId.value = null
    investorName.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('investorId')
    localStorage.removeItem('investorName')
  }

  return { token, investorId, investorName, isAuthenticated, login, logout }
})