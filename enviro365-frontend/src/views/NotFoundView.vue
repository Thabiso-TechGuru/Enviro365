<script setup>
import { useRouter } from 'vue-router'
import Button from 'primevue/button'

const router = useRouter()
</script>

<template>
  <div class="not-found-container">
    <i class="pi pi-exclamation-circle not-found-icon"></i>
    <h1>404</h1>
    <h2>Page Not Found</h2>
    <p>The page you're looking for doesn't exist or has been moved.</p>
    <Button
      label="Back to Dashboard"
      icon="pi pi-home"
      @click="router.push('/')"
    />
  </div>
</template>

<style scoped>
.not-found-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 4rem 1rem;
}

.not-found-icon {
  font-size: 4rem;
  color: var(--p-orange-500);
  margin-bottom: 1rem;
}

h1 {
  font-size: 4rem;
  margin: 0;
  color: var(--p-primary-color);
}

h2 {
  margin: 0.5rem 0 1rem 0;
}

p {
  color: var(--p-text-muted-color);
  margin-bottom: 1.5rem;
}
</style>