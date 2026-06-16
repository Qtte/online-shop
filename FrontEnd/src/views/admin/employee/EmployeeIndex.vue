<template>
  <div >
    <div >
      <div >
        <label style="margin-right: 5px;">
          员工姓名：
        </label>
        <el-input v-model="name" placeholder="请输入员工姓名" style="width:15%"/>
        <el-button type="primary" style="margin-right: 10px;" @click="pageQuery()">查询</el-button>
        <el-button type="primary" style="float:right;" @click="handleAddEmp()">+添加员工</el-button>
      </div>
      <el-table 
        :data="records"
        stripe
        style="width: 100%; margin-top:5%">
        <el-table-column prop="name" label="员工姓名" />
        <el-table-column prop="username" label="账号" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="status" label="账号状态">
          <template slot-scope="scope">
            <div>{{ String(scope.row.status) === '0' ? '禁用' : '启用' }}</div>
          </template>
          
        </el-table-column>
        <!-- </el-table-column> -->
        <el-table-column prop="updateTime" label="最后操作时间" />
        <el-table-column label="操作" width="160" align="center">
          <template slot-scope="scope">
            <el-button  :disabled="scope.row.username != userName " type="text" size="small" class="blueBug" @click="handleUpdateEmp(scope.row)">  <!-- scope.row:当前员工的json对象 -->
              修改
            </el-button>
            <el-button :disabled="scope.row.username === 'admin' || userName != 'admin' " type="text" size="small"  @click="handleStartOrStop(scope.row)" >
              {{ String(scope.row.status) === '1' ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="page"  
      :page-sizes="[4, 6, 8]"
      :page-size="pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total">
    </el-pagination>
    </div>

  </div>
  
</template>

<script>
import axios from '@/api/axios.ts';
export default {
  data() {
    return {
      userName: localStorage.getItem('userName'),
      name:'',  //员工姓名，对应上面的输入框
      page: 1,  //页码
      pageSize: 4,  //页面大小
      total: 0,  //总记录数
      records: [],  //当前页要展示的数据集合
    };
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
      axios.get('/admin/employee/page',{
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
    //pageSize发生变化时触发
    handleSizeChange(pageSize){
      this.pageSize = pageSize
      this.pageQuery()
    },
    // //page发生变化时触发
    handleCurrentChange(page){
      this.page = page
      this.pageQuery()
    },
    //启用禁用员工账号
    handleStartOrStop(row){
      //弹出确认提示框
      this.$confirm('确认要修改当前员工的状态码, 是否继续?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {  //then是个回调函数
        var changeStatus = row.status === 1 ? 0 : 1  //当前状态为0时，改变状态为1；
        axios.post(`/admin/employee/status/${changeStatus}?id=${row.id}`).then(res => {
          if(res.data.code === 1){
            this.$message.success('员工的账号状态修改成功！')
            this.pageQuery();  //重新进行分页查询
          }
        })
      }).catch(err =>{return})
        
      
    },

    //跳转至新增员工页面（组件）
    handleAddEmp(){
      //路由跳转，跳转至新增员工组件
      this.$router.push('/admin/employee/add')
    },
    handleUpdateEmp(row){
      //跳转到修改页面，通过地址栏传递参数
      if(row.username === 'admin'){
        this.$message.error('权限不够，无法修改!')
        return  
      }
      console.log(row.id)
      this.$router.push(`/admin/employee/add?id=${row.id}`)
    }
  }
}
</script>