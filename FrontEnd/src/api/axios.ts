import axios from "axios";

const instance = axios.create({
  baseURL: "/api",
});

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

instance.interceptors.request.use(
  (config) => {
    const token = getRouteToken();
    if (token) {
      config.headers.token = token;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

instance.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401) {
      window.location.href = window.location.hash.startsWith("#/admin")
        ? "/#/admin/login"
        : "/#/user/login";
    }
    return Promise.reject(error);
  }
);

export default instance;
