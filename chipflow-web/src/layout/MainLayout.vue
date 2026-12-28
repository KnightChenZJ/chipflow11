
<template>
  <div class="app-layout">
    <Sidebar />

    <main class="main">
      <Topbar />

      <section class="content">
        <router-view />
      </section>
    </main>
  </div>
</template>

<script setup>
import Sidebar from './Sidebar.vue'
import Topbar from './Topbar.vue'
</script>
