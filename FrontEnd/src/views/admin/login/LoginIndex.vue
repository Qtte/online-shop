  <template>
    <div style="display: flex; justify-content: center; align-items: center;">
      <el-form ref="loginForm" :model="loginForm" label-width="80px">
        <el-form-item label="用户名"> 
          <el-input v-model="username"  placeholder="请输入用户名" class="custom-input"></el-input>
        </el-form-item>
        <el-form-item label="密码">
          <el-input type="password" v-model="password" placeholder="请输入密码" class="custom-input"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="success" @click="login">登录</el-button>
        </el-form-item>
      </el-form>
    </div>
  </template>

  <script>
// import axios from 'axios'
import axios from '@/api/axios.ts';

import { mapActions } from 'vuex';

    export default {
      data() {
        return {
            username: 'admin',
            password: '123456'
          
        };
      },
      methods: {
        login() {
          const params = { username: this.username, password: this.password };

          axios.post('/admin/employee/login', params)
            .then(res => {
              const { code, msg, data } = res.data;
              if (code === 1) {
                console.log('登录成功', data);
                // 提取Token并保存到authToken变量中
                var authToken = res.data.data.token;
                console.log("token"+ authToken)
                localStorage.setItem('adminToken', authToken);
                localStorage.setItem('token', authToken);
                //存储id
                localStorage.setItem('id',data.id);
                localStorage.setItem('userName',data.userName);
                console.log("用户：" + data.userName)
                this.$router.push('/admin/dashboard'); // 跳转到/admin路由路径
                
                
              } else {
                this.$message.error(msg);
              }
            })
            .catch(error => {
              console.error('登录失败', error);
            });
        }
      }
    };
  </script>

  <style>
  </style>
