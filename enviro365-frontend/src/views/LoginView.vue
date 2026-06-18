<template>
  <div class="login-wrapper">
    <div class="login-card">

      <div class="login-brand">
        <span class="brand-icon">💼</span>
        <h1>Enviro365 <span>Investments</span></h1>
        <p>Investor Portal</p>
      </div>

      <form class="login-form" @submit.prevent="handleLogin">

        <div class="field">
          <label for="email">Email Address</label>
          <InputText
            id="email"
            v-model="email"
            type="email"
            placeholder="yourname@enviro365.com"
            :class="{ 'p-invalid': errors.email }"
            autocomplete="email"
          />
          <small v-if="errors.email" class="error-msg">{{ errors.email }}</small>
        </div>

        <div class="field">
          <label for="password">Password</label>
          <Password
            id="password"
            v-model="password"
            placeholder="Enter your password"
            :feedback="false"
            toggleMask
            :class="{ 'p-invalid': errors.password }"
            autocomplete="current-password"
          />
          <small v-if="errors.password" class="error-msg">{{ errors.password }}</small>
        </div>

        <Message v-if="loginError" severity="error" :closable="false">
          {{ loginError }}
        </Message>

        <Button
          type="submit"
          label="Sign In"
          icon="pi pi-sign-in"
          :loading="loading"
          class="login-btn"
        />

      </form>

      <div class="login-footer">
        <p>Having trouble? Contact <strong>support@enviro365.com</strong></p>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import InputText from 'primevue/inputtext'
import Password from 'primevue/password'
import Button from 'primevue/button'
import Message from 'primevue/message'

const router = useRouter()
const authStore = useAuthStore()

const email = ref('')
const password = ref('')
const loading = ref(false)
const loginError = ref(null)
const errors = ref({})

function validate() {
  errors.value = {}
  if (!email.value) errors.value.email = 'Email is required.'
  else if (!/\S+@\S+\.\S+/.test(email.value)) errors.value.email = 'Enter a valid email address.'
  if (!password.value) errors.value.password = 'Password is required.'
  return Object.keys(errors.value).length === 0
}

async function handleLogin() {
  loginError.value = null
  if (!validate()) return

  loading.value = true
  try {
    await authStore.login(email.value, password.value)
    router.push('/dashboard')
  } catch (err) {
    if (err.response?.status === 401 || err.response?.status === 403) {
      loginError.value = 'Invalid email or password. Please try again.'
    } else {
      loginError.value = 'Something went wrong. Please try again later.'
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-wrapper {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  padding: 1rem;
}

.login-card {
  background: white;
  border-radius: 16px;
  padding: 2.5rem;
  width: 100%;
  max-width: 420px;
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.4);
}

.login-brand {
  text-align: center;
  margin-bottom: 2rem;
}

.brand-icon {
  font-size: 2.5rem;
}

.login-brand h1 {
  font-size: 1.5rem;
  font-weight: 700;
  color: #1e293b;
  margin: 0.5rem 0 0.25rem;
}

.login-brand h1 span {
  color: #10b981;
}

.login-brand p {
  color: #64748b;
  font-size: 0.9rem;
  margin: 0;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
}

.field label {
  font-size: 0.875rem;
  font-weight: 600;
  color: #374151;
}

.field :deep(.p-inputtext),
.field :deep(.p-password-input) {
  width: 100%;
}

.field :deep(.p-password) {
  width: 100%;
}

.error-msg {
  color: #ef4444;
  font-size: 0.8rem;
}

.login-btn {
  width: 100%;
  padding: 0.75rem;
  font-size: 1rem;
  background: #10b981;
  border: none;
  margin-top: 0.5rem;
}

.login-btn:hover {
  background: #059669 !important;
}

.login-footer {
  text-align: center;
  margin-top: 1.5rem;
  color: #94a3b8;
  font-size: 0.8rem;
}
</style>