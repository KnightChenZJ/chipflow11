<template>
  <div class="app-layout">
    <Sidebar />

    <main class="main">
      <Topbar />

      <section class="content">
        <router-view v-slot="{ Component, route }">
          <Transition name="cf-page" mode="out-in">
            <div :key="route.path" class="cf-page-stage">
              <component :is="Component" />
            </div>
          </Transition>
        </router-view>
      </section>
    </main>
  </div>
</template>

<script setup>
import Sidebar from './Sidebar.vue'
import Topbar from './Topbar.vue'
</script>
