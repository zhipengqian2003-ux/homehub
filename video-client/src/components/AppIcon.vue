<template>
  <svg
    class="app-icon"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    stroke-width="1.8"
    stroke-linecap="round"
    stroke-linejoin="round"
    aria-hidden="true"
  >
    <template v-if="name === 'video'">
      <rect x="3.5" y="6.5" width="12.5" height="11" rx="2.5" />
      <path d="m16 10 4.5-2.5v9L16 14" />
    </template>
    <template v-else-if="name === 'user'">
      <circle cx="12" cy="8" r="3.5" />
      <path d="M5 20c.7-3.3 3.2-5 7-5s6.3 1.7 7 5" />
    </template>
    <template v-else-if="name === 'lock'">
      <rect x="4.5" y="10" width="15" height="10" rx="2.5" />
      <path d="M8 10V7a4 4 0 0 1 8 0v3m-4 4v2" />
    </template>
    <template v-else-if="name === 'shuffle'">
      <path d="M16 3h5v5M4 20 20.5 3.5M21 16v5h-5M4 4l5 5m4 4 8 8" />
    </template>
    <template v-else-if="name === 'arrow-right'">
      <path d="M4 12h15m-6-6 6 6-6 6" />
    </template>
    <template v-else-if="name === 'logout'">
      <path d="M10 4H5.5A1.5 1.5 0 0 0 4 5.5v13A1.5 1.5 0 0 0 5.5 20H10m4-4 4-4-4-4m4 4H9" />
    </template>
    <template v-else-if="name === 'camera'">
      <path d="M4 8h3l1.5-2h7L17 8h3v11H4z" />
      <circle cx="12" cy="13.5" r="3.2" />
    </template>
    <template v-else-if="name === 'mic'">
      <rect x="9" y="3" width="6" height="12" rx="3" />
      <path d="M5.5 11a6.5 6.5 0 0 0 13 0M12 18v3m-4 0h8" />
    </template>
    <template v-else-if="name === 'mic-off'">
      <path d="M9 9V6a3 3 0 0 1 5.8-1.2M15 10v3a3 3 0 0 1-5.7 1.2M5.5 11a6.5 6.5 0 0 0 11.1 4.6M12 18v3m-4 0h8M3 3l18 18" />
    </template>
    <template v-else-if="name === 'camera-off'">
      <path d="M4 8h3l1.5-2h5M17 8h3v11H4V9m5 0 6 6m-5-1a3.2 3.2 0 0 0 4 4m2-2-2-2m2-2a3.2 3.2 0 0 0-4-4M3 3l18 18" />
    </template>
    <template v-else-if="name === 'switch'">
      <path d="m17 1 4 4-4 4M3 5h18M7 23l-4-4 4-4m14 4H3" />
    </template>
    <template v-else-if="name === 'phone'">
      <path d="M7 3H4a1 1 0 0 0-1 1c0 9.4 7.6 17 17 17a1 1 0 0 0 1-1v-3l-5-2-2 3a14 14 0 0 1-7-7l3-2-2-6z" />
    </template>
  </svg>
</template>

<script setup>
defineProps({ name: { type: String, required: true } })
</script>

<style scoped>
.app-icon { display: block; width: 1.2em; height: 1.2em; flex: 0 0 auto; }
</style>
