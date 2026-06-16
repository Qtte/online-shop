  <template>
    <div class="container">
      <div class="form-container">
      <el-form ref="ruleForm" :model="ruleForm" :rules="rules">  <!-- ref给这个表单元素一个名称，可以在组件中引用 -->
        <el-form-item label="账号:" prop="username">
          <el-input v-model="ruleForm.username" placeholder="请输入账号" maxlength="20" style="width: 200px; margin-right: 10px;"/>
        </el-form-item>
        <el-form-item label="密码:" prop="password">
          <el-input type="password" v-model="ruleForm.password" placeholder="请输入密码" maxlength="20" style="width: 200px;"/>
        </el-form-item>
        <el-form-item label="再次输入密码:" prop="confirmPassword">
          <el-input type="password" v-model="ruleForm.confirmPassword" placeholder="请再次输入密码" maxlength="20" style="width: 200px;"/>
        </el-form-item>
        <el-form-item label="用户姓名:" prop="name">
          <el-input v-model="ruleForm.name" placeholder="请输入用户姓名" maxlength="12" style="width: 200px;"/>
        </el-form-item>
        <el-form-item label="性别:" prop="sex">
          <el-radio-group v-model="ruleForm.sex">
            <el-radio label="男" />
            <el-radio label="女" />
          </el-radio-group>
        </el-form-item>
        <div class="subBox address">
          <el-button type="success" @click="submitForm('ruleForm')">
            注册
          </el-button>
          <el-button @click="() => $router.push('/user/login')">
            取消
          </el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script lang="js">
import axios from '@/api/axios.ts';
export default {
  data(){
    return{
      ruleForm:{
        name: '',
        username: '',
        password: '',
        confirmPassword: '',
        sex: '1',
      },
      rules:{  //校验规则
        name:[
          {required:true, message: '请输入员工姓名', trigger: 'blur'}
        ],
        username:[
          {required:true, message: '请输入员工账号', trigger: 'blur'}
        ],
        password:[
          {required:true, 
            trigger: 'blur', 
            validator: (rule, value, callback) => {
              if (value === '' || !/^(?=.*[a-z])(?=.*[A-Z]).{6,}$/.test(value)) {
                // Ensure at least one lowercase letter, one uppercase letter, and minimum length of 6 characters
                callback(new Error('密码要求大小写字母且长度不少于6位！'));
              } else {
                callback();
              }
            },
          }
        ],
        confirmPassword:[
          {required:true, 
            trigger: 'blur', 
            validator: (rule, value, callback) => {
              if (value != this.ruleForm.password) {
                callback(new Error('两次输入的密码不一致！'));
              } else {
                callback();
              }
            },
          }
        ],
      }
    }
  },
  methods:{
    submitForm(formName){
      //提交表单时，再次进行表单校验，防止非法数据提交
      this.$refs[formName].validate((valid) => {
        if(valid){  //校验通过
          axios.post('/user/user/register',this.ruleForm)
            .then(res => {
              if(res.data.code === 1){
                this.$message.success('注册成功');
                this.$router.push('/user/login');
              }else{
                this.$message.error(res.data.msg);
              }
            })
        }
      })
    },
  }
}
</script>

<style>
.container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 50vh; /* 让容器占据整个视口高度 */
}
.form-container .el-form-item {
  display: flex;
  align-items: center;
}

.form-container .el-form-item label {
  width: 110px; /* 调整 label 的宽度，根据需要自行调整 */
}

.form-container .el-input {
  width: 200px; /* 调整 input 的宽度，根据需要自行调整 */
}
</style>