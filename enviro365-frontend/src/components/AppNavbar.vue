<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import Avatar from 'primevue/avatar'
import Button from 'primevue/button'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const navLinks = [
  { label: 'Dashboard', icon: 'pi pi-home', to: '/dashboard' },
  { label: 'Withdraw', icon: 'pi pi-arrow-circle-down', to: '/withdraw' },
  { label: 'History', icon: 'pi pi-history', to: '/history' },
]

function isActive(path) {
  return route.path === path
}

/**
 * Returns initials from the logged-in investor's full name.
 * e.g. "Thabo Nkosi" -> "TN"
 */
const initials = computed(() => {
  if (!authStore.investorName) return '?'
  return authStore.investorName
    .split(' ')
    .map(n => n[0])
    .join('')
    .toUpperCase()
    .slice(0, 2)
})

function handleLogout() {
  authStore.logout()
  router.push('/login')
}
</script>

<template>
  <header class="app-header">
    <div class="header-content">

      <!-- Brand -->
      <div class="brand" @click="router.push('/dashboard')">
        <i class="pi pi-shield brand-icon"></i>
        <div class="brand-text">
          <span class="brand-title">Enviro365 Investments</span>
          <span class="brand-subtitle">Withdrawal Management</span>
        </div>
      </div>

      <!-- Navigation links -->
      <nav class="nav-links">
        <button
          v-for="link in navLinks"
          :key="link.to"
          class="nav-link"
          :class="{ active: isActive(link.to) }"
          @click="router.push(link.to)"
        >
          <i :class="link.icon"></i>
          <span>{{ link.label }}</span>
        </button>
      </nav>

      <!-- Logged-in investor info + logout -->
      <div class="investor-info">
        <Avatar :label="initials" shape="circle" class="investor-avatar" />
        <span class="investor-name">{{ authStore.investorName }}</span>
        <Button
          icon="pi pi-sign-out"
          text
          rounded
          severity="secondary"
          v-tooltip.bottom="'Sign out'"
          @click="handleLogout"
        />
      </div>

    </div>
  </header>
</template>

<style scoped>
.app-header {
  background-color: var(--p-content-background);
  border-bottom: 1px solid var(--p-content-border-color);
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  gap: 1.5rem;
  padding: 0.75rem 1.5rem;
  flex-wrap: wrap;
}

/* Brand */
.brand {
  display: flex;
  align-items: center;
  gap: 0.6rem;
  cursor: pointer;
  flex-shrink: 0;
}

.brand-icon {
  font-size: 1.8rem;
  color: var(--p-primary-color);
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
}

.brand-title {
  font-weight: 700;
  font-size: 1.05rem;
}

.brand-subtitle {
  font-size: 0.75rem;
  color: var(--p-text-muted-color);
}

/* Nav links */
.nav-links {
  display: flex;
  gap: 0.5rem;
  flex: 1;
}

.nav-link {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 1rem;
  border: none;
  background: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: 500;
  color: var(--p-text-muted-color);
  transition: background-color 0.15s, color 0.15s;
}

.nav-link:hover {
  background-color: var(--p-content-hover-background);
  color: var(--p-text-color);
}

.nav-link.active {
  background-color: var(--p-primary-50);
  color: var(--p-primary-color);
}

/* Investor info */
.investor-info {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  flex-shrink: 0;
  margin-left: auto;
}

.investor-avatar {
  background-color: var(--p-primary-color);
  color: var(--p-primary-contrast-color);
  font-weight: 700;
  flex-shrink: 0;
}

.investor-name {
  font-size: 0.9rem;
  font-weight: 500;
  color: var(--p-text-color);
}

/* Responsive */
@media (max-width: 768px) {
  .header-content {
    flex-direction: column;
    align-items: stretch;
  }

  .nav-links {
    justify-content: center;
  }

  .investor-info {
    justify-content: center;
    margin-left: 0;
  }
}
</style>