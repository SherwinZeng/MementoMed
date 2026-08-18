import { createApp } from 'vue';
import ElementPlus from 'element-plus';

import 'element-plus/dist/index.css';

import App from './App.vue';
import { createAdminContainer, installAdminContainer } from './bootstrap/admin-container';
import { createAdminRouter } from './presentation/router';
import './presentation/styles/tokens.css';
import './presentation/styles/base.css';

const adminContainer = createAdminContainer();
const application = createApp(App);

installAdminContainer(application, adminContainer);
application.use(createAdminRouter(adminContainer.session));
application.use(ElementPlus);
application.mount('#app');
