import axios from 'axios';

const instance = axios.create({
  baseURL: '/api', // 基础URL
});

// 请求拦截器
instance.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('authentication');
    if (token) {
      config.headers['authentication'] = token;
        }
    return config;
  },
  (error) => {
    console.log("登陆错误")
  }
);

// 响应拦截器
instance.interceptors.response.use(
  (response) => {
    // 在这里可以对响应进行一些处理
    return response;
  },
  (error) => {
    if (error.response && error.response.status === 401) {
      // 401错误，用户认证失败，跳转到登录页面
      window.location.href = '/#/user/login';
    }
    return Promise.reject(error);
  }
);


export default instance;
