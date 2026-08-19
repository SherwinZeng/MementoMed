<template>
  <div class="mingming-portrait" :class="`mingming-portrait--${variant}`">
    <img src="/assets/brand/mingming_doctor.png" :alt="alt" />
  </div>
</template>

<script setup lang="ts">
withDefaults(
  defineProps<{
    alt?: string;
    variant?: 'badge' | 'avatar' | 'stage';
  }>(),
  {
    alt: '铭铭医生',
    variant: 'badge',
  },
);
</script>

<style scoped>
.mingming-portrait {
  position: relative;
  isolation: isolate;
  width: 100%;
  height: 100%;
  overflow: hidden;
  border: 1px solid #e7c3c0;
  background: #fff9f6 url('/assets/brand/mingming_blush_floral.png') center / cover no-repeat;
  box-shadow:
    inset 0 0 0 1px rgba(255, 255, 255, 0.72),
    0 12px 28px rgba(112, 65, 66, 0.12);
}

.mingming-portrait img {
  position: relative;
  z-index: 1;
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center center;
  filter: drop-shadow(0 9px 12px rgba(43, 28, 24, 0.16));
}

.mingming-portrait--badge {
  border-radius: 15px;
}

.mingming-portrait--badge img {
  object-position: 50% 48%;
}

.mingming-portrait--avatar {
  border-radius: 12px;
}

.mingming-portrait--avatar img {
  object-position: 50% 46%;
}

.mingming-portrait--stage {
  border-radius: 28px;
}

.mingming-portrait--stage img {
  object-position: 50% 50%;
}
</style>
