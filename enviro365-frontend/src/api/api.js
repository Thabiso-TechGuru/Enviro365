import axios from 'axios'

/**
 * Centralised Axios instance for all API calls to the
 * Spring Boot backend.
 *
 * Base URL points to our Spring Boot server running on port 8080.
 * CORS is configured on the backend (CorsConfig.java) to allow
 * requests from our Vue dev server on port 5173.
 */
const apiClient = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json',
  },
})

/**
 * Request interceptor — attaches the JWT token to every outgoing
 * request automatically. The token is stored in localStorage after
 * a successful login and cleared on logout.
 */
apiClient.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export default {

  // ─── Auth ───────────────────────────────────────────────

  /**
   * Logs in an investor and returns a JWT token + investor details.
   * @param {string} email
   * @param {string} password
   */
  login(email, password) {
    return apiClient.post('/auth/login', { email, password })
  },

  // ─── Investors ──────────────────────────────────────────

  /**
   * Fetches a single investor by ID, including their
   * full portfolio of investment products.
   */
  getInvestor(investorId) {
    return apiClient.get(`/investors/${investorId}`)
  },

  /**
   * Fetches all investors in the system.
   */
  getAllInvestors() {
    return apiClient.get('/investors')
  },

  // ─── Withdrawals ────────────────────────────────────────

  /**
   * Submits a new withdrawal request.
   * @param {Object} withdrawalData - { productId, amount }
   */
  createWithdrawal(withdrawalData) {
    return apiClient.post('/withdrawals', withdrawalData)
  },

  /**
   * Fetches withdrawal history for a specific product.
   */
  getWithdrawalHistory(productId) {
    return apiClient.get(`/withdrawals/product/${productId}`)
  },

  /**
   * Downloads a CSV export of withdrawals.
   * Returns a blob for file download.
   * @param {Object} filters - { productId, startDate, endDate } - all optional
   */
  exportWithdrawalsCsv(filters = {}) {
    return apiClient.get('/export/withdrawals', {
      params: filters,
      responseType: 'blob',
    })
  },
}