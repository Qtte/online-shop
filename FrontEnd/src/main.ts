import Vue from "vue";
import App from "./App.vue";
import router from "./router";
import ElementUI from "element-ui";
import "element-ui/lib/theme-chalk/index.css";
import store from "./store";
import axios from "axios";

const getRouteToken = () => {
  const hash = window.location.hash || "";
  if (hash.startsWith("#/admin")) {
    return localStorage.getItem("adminToken") || localStorage.getItem("token");
  }
  if (hash.startsWith("#/user")) {
    return localStorage.getItem("userToken") || localStorage.getItem("token");
  }
  return (
    localStorage.getItem("adminToken") ||
    localStorage.getItem("userToken") ||
    localStorage.getItem("token")
  );
};

axios.defaults.headers.common.token = getRouteToken();

axios.interceptors.request.use(
  (config) => {
    const token = getRouteToken();
    if (token) {
      config.headers.token = token;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

Vue.config.productionTip = false;
Vue.use(ElementUI);

new Vue({
  router,
  store,
  render: (h) => h(App),
}).$mount("#app");
