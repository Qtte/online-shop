<template>
    <div class="container">
      <el-form ref="ruleForm" :model="ruleForm" :rules="rules" label-width="180px">  <!-- ref给这个表单元素一个名称，可以在组件中引用 -->
        <el-form-item label="账号:" prop="username">
          <el-input v-model="ruleForm.username" placeholder="请输入账号" maxlength="20" />
        </el-form-item>
        <el-form-item label="员工姓名:" prop="name">
          <el-input v-model="ruleForm.name" placeholder="请输入员工姓名" maxlength="12" />
        </el-form-item>
        <el-form-item label="手机号:" prop="phone">
          <el-input v-model="ruleForm.phone" placeholder="请输入手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="性别:" prop="sex">
          <el-radio-group v-model="ruleForm.sex">
            <el-radio label="男" />
            <el-radio label="女" />
          </el-radio-group>
        </el-form-item>
        <el-form-item label="身份证号:" prop="idNumber" class="idNumber">
          <el-input v-model="ruleForm.idNumber" placeholder="请输入身份证号" maxlength="20" />
        </el-form-item>
        <div class="subBox address">
          <!-- <el-form-item> -->
          <el-button @click="() => $router.push('/admin/employee')">
            取消
          </el-button>
          <el-button type="primary" :class="{ continue: actionType === 'add' }" @click="submitForm('ruleForm', false)">
            保存
          </el-button>
          <el-button v-if="actionType == 'add'" type="primary" @click="submitForm('ruleForm', true)">
            保存并继续添加
          </el-button>
          <!-- </el-form-item> -->
        </div>
      </el-form>
    </div>
</template>

<script lang="js">
import axios from '@/api/axios.ts';
export default {
  
  data(){
    return{
      actionType: 'add',  //当前操作类型：新增（add）或者修改（update）
      ruleForm:{
        name: '',
        username: '',
        sex: '1',
        phone: '',
        idNumber: ''
      },
      rules:{  //校验规则
        name:[
          {required:true, message: '请输入员工姓名', trigger: 'blur'}
        ],
        username:[
          {required:true, message: '请输入员工账号', trigger: 'blur'}
        ],
        phone:[
          {required:true, trigger: 'blur', validator:(rule,value,callback)=>{
            if(value ==='' || (!/^1(3|4|5|6|7|8)\d{9}$/.test(value))){  //不满住手机号码格式
              callback(new Error('请输入正确的手机号！'))
            }else{  //满足格式要求，结束校验
              callback()
            }
            }
          }
        ],
        idNumber:[
          {required:true, trigger: 'blur', validator:(rule,value,callback)=>{
            if(value ==='' || !(/(^\d{15}$)|(^\d{18}$)|(^\d{17}(X|x)$)/.test(value))){  //不满住手机号码格式
              callback(new Error('请输入正确的身份证号！'))
            }else{  //满足格式要求，结束校验
              callback()
            }
            }
          }
        ]
      }
    }
  },
  created(){
    //获取路由参数（id），如果有为修改操作，否则为新增操作
    this.actionType = this.$route.query.id ? 'update' : 'add' //$route：路由对象，如/employee/add?id=9
    if(this.actionType === 'update'){  
      //修改操作，需要根据id查询员工信息用于页面回显
      var id = this.$route.query.id
      axios.get(`/admin/employee/${id}`).then(res => {
        if(res.data.code === 1){
          this.ruleForm = res.data.data
        }
      })
    }
  },

  methods:{
    submitForm(formName,isContinue){
      //提交表单时，再次进行表单校验，防止非法数据提交
      this.$refs[formName].validate((valid) => {
        if(valid){  //校验通过
          if(this.actionType === 'add'){  //新增操作
            axios.post('/admin/employee',this.ruleForm).then((res) => {
            if(res.data.code === 1){
              this.$message.success('员工添加成功')
              if(isContinue){ //继续添加员工
                this.ruleForm = {  //将表格数据清空
                  name: '',
                  username: '',
                  sex: '1',
                  phone: '',
                  idNumber: ''
                  }
                }else{
                  this.$router.push('/admin/employee')
                }
            }else{
              this.$message.error(res.data.msg)
            }
            })
          }
          else{  //修改操作
            axios.put('admin/employee',this.ruleForm).then(res => {
              if(res.data.code === 1){
                this.$message.success('员工信息修改成功！')
                this.$router.push('/admin/employee')
              }
            })
          }
        }
      })
    },
    
  }
}
</script>

<style>

</style>