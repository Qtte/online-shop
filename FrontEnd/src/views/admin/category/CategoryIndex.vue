<template>
    <div>
      <div>
        <label style="margin-right: 5px;">
          分类名称：
        </label>
        <el-input v-model="name" placeholder="请输入分类名称" style="width:15%"/>
        <el-button type="primary" style="margin-right: 10px;" @click="pageQuery()">查询</el-button>
        <el-button type="primary" style="float:right;margin-bottom: 20px;" @click="handleAddCategory()">+添加商品分类</el-button>
      </div>
      <el-table
        :data="records"
        stripe
        style="width: 100%;">
        <el-table-column prop="name" label="分类名称" />
        <el-table-column prop="sort" label="排序" />
        <el-table-column prop="status" label="状态" >
          <template slot-scope="scope">
            <div>{{ String(scope.row.status) === '0' ? '禁用' : '启用' }}</div>
          </template>
        </el-table-column>
        <!-- </el-table-column> -->
        <el-table-column prop="updateTime" label="最后操作时间" />
        <el-table-column label="操作" width="160" align="center">
          <template slot-scope="scope">
            <el-button type="text" size="small" class="blueBug" @click="handleUpdateCategory(scope.row)">  <!-- scope.row:当前员工的json对象 -->
              修改
            </el-button>
            <el-button :disabled="scope.row.username === 'admin'" type="text" size="small"  @click="handleStartOrStop(scope.row)" >
              {{ String(scope.row.status) === '1' ? '禁用' : '启用' }}
            </el-button>
            <el-button type="text" size="small" class="redBug" @click="handleDeleteCategory(scope.row)">  <!-- scope.row:当前员工的json对象 -->
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 添加分类对话框 -->
      <el-dialog :title="classData.title"
              :visible.sync="classData.dialogVisible"
              width="30%"
              :before-close="handleClose">
      <el-form ref="classData"
              :model="classData"
              class="demo-form-inline"
              :rules="rules"
              label-width="100px">
        <el-form-item label="分类名称："
                      prop="name">
          <el-input v-model="classData.name"
                    placeholder="请输入分类名称"
                    maxlength="20" />
        </el-form-item>
        <el-form-item label="排序："
                      prop="sort">
          <el-input v-model="classData.sort"
                    placeholder="请输入排序" />
        </el-form-item>
      </el-form>
      <span slot="footer"
            class="dialog-footer">
        <el-button size="medium"
                  @click="
            ;(classData.dialogVisible = false), $refs.classData.resetFields()
                  ">取 消</el-button>
        <el-button type="primary"
                  :class="{ continue: actionType === 'add' }"
                  size="medium"
                  @click="submitForm()">确 定</el-button>
        <el-button v-if="action != 'edit'"
                  type="primary"
                  size="medium"
                  @click="submitForm('go')">
          保存并继续添加
        </el-button>
      </span>
    </el-dialog>
    </div>

</template>
<script lang="js">
  import axios from '@/api/axios.ts';
  export default {
    data() {
      return {
        id : '',  //分类id
        name: '',  //分类名称，对应上面的输入框
        actionType: '',  //操作类型，修改/新增
        action: '',
        page: 1,  //页码
        pageSize: 20,  //页面大小
        total: 0,  //总记录数
        status: '',  //分类状态
        type: '1',  //之后要删去！
        records: [],  //当前页要展示的数据集合

        classData :{
          title: '添加菜品分类',
          dialogVisible: false,
          categoryId: '',
          name: '',
          sort: ''
        }
      };
    },
    computed:{  //定义根据组件的data属性计算得到的属性,这些属性的值会根据其依赖的data属性的变化而自动更新
      rules() {
      return {
        name: [
          {
            required: true,  //必填
            trigger: 'blur',
            validator: (rule, value, callback) => {
              // const reg = /[\u4e00-\u9fa5]/
              var reg = new RegExp('^[A-Za-z\u4e00-\u9fa5]+$')  //至少一个字母或中文开头
              if (!value) {
                callback(new Error(this.classData.title + '不能为空'))
              } else if (value.length < 2) {
                callback(new Error('分类名称输入不符，请输入2-20个字符'))
              } else if (!reg.test(value)) {
                callback(new Error('分类名称包含特殊字符'))
              } else {
                callback()
              }
            }
          }
        ],
        sort: [
          {
            required: true,  //必填
            trigger: 'blur',
            validator: (rule, value, callback) => {
              if (value || String(value) === '0') {
                const reg = /^\d+$/  //至少一个数字开头
                if (!reg.test(value)) {
                  callback(new Error('排序只能输入数字类型'))
                } else if (Number(value) > 99) {
                  callback(new Error('排序只能输入0-99数字'))
                } else {
                  callback()
                }
              } else {
                callback(new Error('排序不能为空'))
              }
            }
          }
        ]
      }
    },
    },

    created() {
      // 在组件创建时自动触发查询操作
      this.pageQuery();
    },
    methods:{
      //分页查询
      pageQuery(){
        const params = {name:this.name, page:this.page, pageSize:this.pageSize}
        //发送axios请求，访问后端服务，获取分页数据
        axios.get('/admin/category/page',{
          params})
              .then(res => {
                //判断返回是否正常
                if (res.data.code === 1) {
                  console.log("查询成功！")
                  this.total = res.data.data.total
                  this.records = res.data.data.records
                }
              })
              .catch(err => {
                //element-ui提示框写法
                this.$message.error('请求出错了:' + err.message)
              });
      },
      //新增分类
      handleAddCategory(){
        this.$router.push('/admin/category/add');
      },
      //启用禁用分类
      handleStartOrStop(row){
        //弹出确认提示框
        this.$confirm('确认要修改当前分类的状态吗, 是否继续?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {  //then是个回调函数
          var changeStatus = row.status === 1 ? 0 : 1  //当前状态为0时，改变状态为1；
          axios.post(`/admin/category/status/${changeStatus}?id=${row.id}`).then(res => {
            if(res.data.code === 1){
              this.$message.success('分类状态修改成功！')
              this.pageQuery();  //重新进行分页查询
            }
          })
        }).catch(err =>{return})
          
        
      },
      //修改分类
      handleUpdateCategory(row){
        this.$router.push(`/admin/category/add?id=${row.id}`);
      },
      //数据提交
      submitForm(st) {  //st为空时，只有保存按钮；st不为空时，有保存并继续添加按钮
        if (this.action === 'add') {  //新增操作
          this.$refs.classData.validate((value) => {
            if (value) {
              axios.post('/admin/category',{
                name: this.classData.name,
                type: this.type,
                sort: this.classData.sort
              })
                .then(res => {
                  if (res.data.code === 1) {
                    this.$message.success('分类添加成功！')
                    this.$refs.classData.resetFields()  //清空输入框
                    if (!st) {
                      this.classData.dialogVisible = false  //
                    }
                    this.pageQuery()  //重新加载数据
                  } else {
                    this.$message.error(res.data.desc || res.data.msg)
                  }
                })
                .catch(err => {
                  this.$message.error('请求出错了：' + err.message)
                })
              }
            })
        } else {  //修改操作
          this.$refs.classData.validate((value) => {
            if (value) {
              axios.put('/admin/category',{
                id: this.classData.id,
                name: this.classData.name,
                sort: this.classData.sort
              })
                .then(res => {
                  if (res.data.code === 1) {
                    this.$message.success('分类修改成功！')
                    this.classData.dialogVisible = false
                    this.$refs.classData.resetFields()
                    this.pageQuery()
                  } else {
                    this.$message.error(res.data.desc || res.data.msg)
                  }
                })
                .catch(err => {
                  this.$message.error('请求出错了：' + err.message)
                })
            }
          })
        }
      },
      //删除分类
      handleDeleteCategory(row){
        //弹出确认提示框
        this.$confirm('确认要修改当前分类的状态吗, 是否继续?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {  
          var changeStatus = row.status === 1 ? 0 : 1  //当前状态为0时，改变状态为1；
          axios.delete(`/admin/category?id=${row.id}`).then(res => {
            if(res.data.code === 1){
              this.$message.success('分类状态删除成功！')
              this.pageQuery();  //重新进行分页查询
            }
          })
        }).catch(err =>{return})
      },
      // 关闭弹窗
      handleClose(st) {
        console.log(this.$refs.classData, 'this.$refs.classData')
        this.classData.dialogVisible = false
        //对该表单项进行重置，将其值重置为初始值并移除校验结果
        this.$refs.classData.resetFields()
      }
    }
  }
</script>


<style>
  .redBug {
    color: red;
  }

  .blueBug {
    color: blue;
  }
</style>