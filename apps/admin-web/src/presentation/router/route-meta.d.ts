import 'vue-router';

export {};

declare module 'vue-router' {
  interface RouteMeta {
    readonly requiresAuth?: boolean;
    readonly title: string;
    readonly eyebrow?: string;
  }
}
