<template>
  <div>
    <div class="container">
      <div class="form-container">

        <el-form ref="ruleForm" :model="ruleForm" :rules="rules">  <!-- ref给这个表单元素一个名称，可以在组件中引用 -->
        <el-form-item label="分类名称:" prop="name">
          <el-input v-model="ruleForm.name" placeholder="请输入分类名"  :style="{ width: '200px' }"/>
        </el-form-item>
        <el-form-item label="排序:" prop="sort">
          <el-input v-model="ruleForm.sort" placeholder="请输入排序值"  @change="handleSortChange" :style="{ width: '200px' }"/>
        </el-form-item>
        <div>
          <!-- <el-form-item> -->
          <el-button @click="() => $router.push('/admin/category')">
            取消
          </el-button>
          <el-button type="primary" :class="{ continue: actionType === 'add' }" @click="submitForm( false)">
            保存
          </el-button>
          <el-button v-if="actionType == 'add'" type="primary" @click="submitForm(true)">
            保存并继续添加
          </el-button>
          <!-- </el-form-item> -->
        </div>
      </el-form>
     </div>
    </div>
  </div>
</template>

<script>
import axios from '@/api/axios.ts';

export default {
  data() {
      return {
        actionType: '',  //当前操作类型：新增（add）或者修改（update）
        ruleForm:{
          name: '',
          sort: '',
          id: ''
        },

        rules:{  //校验规则
          name:[
            { required: true, message: '请输入分类名称', trigger: 'blur' },
            { min: 2, max: 20, message: '分类名称长度为2到20个字符', trigger: 'blur' }
          ],
          sort: [
            { required: true, message: '请输入排序值', trigger: 'blur' },
            {
              validator: (rule, value, callback) => {
                const reg = /^[0-9]{1,2}$/; // 正则表达式，匹配 0 到 99 的数字
                if (!reg.test(value)) {
                  callback(new Error('排序值范围为0到99'));
                } else {
                  callback();
                }
              },
              trigger: 'blur'
            }
          ]
        },
      }
  },
  created(){
      //获取路由参数（id），如果有为修改操作，否则为新增操作
      this.actionType = this.$route.query.id ? 'update' : 'add' //$route：路由对象，如/employee/add?id=9
      console.log(this.actionType)

      if(this.actionType === 'update'){  
        //修改操作，需要根据id查询分类信息用于页面回显
        var id = this.$route.query.id
        
        axios.get(`/admin/category?id=${id}`).then(res => {
          if(res.data.code === 1){
            this.ruleForm = res.data.data
          }
        })
      }
  },
  methods: {
    handleSortChange() {
      this.$refs.ruleForm.validateField('sort');
    },
    submitForm(continueAdding) {
      this.$refs.ruleForm.validate((valid) => {
        if (valid) {
          if(this.actionType === 'add'){  //新增操作
            axios.post('/admin/category', this.ruleForm)
            .then(res => {
              if (res.data.code === 1) {
                this.$message.success('保存成功');
                if (continueAdding) {
                  // 清空表单数据，继续添加
                  this.ruleForm = {
                    categoryName: '',
                    sort: ''
                  };
                } else {
                  this.$router.push('/admin/category');
                }
              } else {
                this.$message.error(res.data.msg);
              }
            });
          }else{  //修改操作
            //保存id
            this.ruleForm.id = this.$route.query.id
            axios.put('admin/category',this.ruleForm)
            .then(res => {
              if (res.data.code === 1) {
                this.$message.success('修改成功');
                this.$router.push('/admin/category');
              }else {
                this.$message.error(res.data.msg);
              }
            })
          }

        }
      });
    },
    
  },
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