<script setup>
import { RouterView, useRoute } from 'vue-router'
import AppNavbar from '@/components/AppNavbar.vue'
import Toast from 'primevue/toast'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const route = useRoute()
</script>

<template>
  <div class="app-container">

    <AppNavbar v-if="authStore.isAuthenticated" />

    <!-- Login page gets no padding/max-width so it can fill the screen -->
    <main :class="authStore.isAuthenticated ? 'main-content' : 'main-fullscreen'">
      <RouterView />
    </main>

    <Toast />

  </div>
</template>

<style scoped>
.app-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: var(--p-content-background);
}

/* Authenticated pages — centred with max width */
.main-content {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 2rem 1rem;
}

/* Login page — completely fullscreen, no constraints */
.main-fullscreen {
  flex: 1;
  display: flex;
  flex-direction: column;
}
</style>