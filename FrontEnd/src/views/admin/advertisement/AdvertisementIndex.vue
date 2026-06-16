<template>
  <div>
    <div>
      <el-button type="primary" style="float:right;margin-bottom: 20px;" @click="addGoodstype('add')">+添加广告</el-button>
    </div>
    <el-table
      :data="records"
      stripe
      style="width: 100%;">
      <el-table-column prop="name" label="广告名称" />
      <el-table-column prop="image"
                         label="图片">
          <template slot-scope="scope">
            <el-image style="width: 60px; height: 40px; border: none; cursor: pointer"
                      :src="scope.row.image">
              <div slot="error"
                   class="image-slot">
                <img src="./../../../assets/noImg.png"
                     style="width: auto; height: 40px; border: none">
              </div>
            </el-image>
          </template>
      </el-table-column>
      <!-- <el-table-column prop="status" label="状态" >
        <template slot-scope="scope">
          <div>{{ String(scope.row.status) === '0' ? '禁用' : '启用' }}</div>
        </template>
      </el-table-column> -->
      <!-- </el-table-column> -->
      <el-table-column label="操作" width="160" align="center">
        <template slot-scope="scope">
          <el-button type="text" size="small" class="blueBug" @click="addGoodstype(scope.row.id)">
            修改
          </el-button>
          <!-- <el-button :disabled="scope.row.username === 'admin'" type="text" size="small"  @click="handleStartOrStop(scope.row)" >
            {{ String(scope.row.status) === '1' ? '禁用' : '启用' }}
          </el-button> -->
          <el-button type="text" size="small" class="redBug" @click="handleDeleteAdvertisement(scope.row)"> 
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>

</template>
<script lang="js">
import axios from '@/api/axios.ts';
export default {
  data() {
    return {
      id : '',  //广告id
      name: '',  //广告名称，对应上面的输入框
      actionType: '',  //操作类型，修改/新增
      type: '1',  //之后要删去！
      records: [],  //当前页要展示的数据集合
    };
  },
  computed:{  //定义根据组件的data属性计算得到的属性,这些属性的值会根据其依赖的data属性的变化而自动更新
    rules() {
    return {
      name: [
        {
          required: true,  //必填
          trigger: 'blur',
          validator: (value, callback) => {
            // const reg = /[\u4e00-\u9fa5]/
            var reg = new RegExp('^[A-Za-z\u4e00-\u9fa5]+$')  //至少一个字母或中文开头
            if (!value) {
              callback(new Error('广告不能为空'))
            } else if (value.length < 2) {
              callback(new Error('广告名称输入不符，请输入2-20个字符'))
            } else if (!reg.test(value)) {
              callback(new Error('广告名称包含特殊字符'))
            } else {
              callback()
            }
          }
        }
      ],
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
      //发送axios请求，访问后端服务，获取分页数据
      axios.get('/admin/advertisement',)
            .then(res => {
              //判断返回是否正常
              if (res.data.code === 1) {
                console.log("查询成功！")
                this.records = res.data.data
              }
            })
            .catch(err => {
              //element-ui提示框写法
              this.$message.error('请求出错了:' + err.message)
            });
    },
    //启用禁用分类
    // handleStartOrStop(row){
    //   //弹出确认提示框
    //   this.$confirm('确认要修改当前分类的状态吗, 是否继续?', '提示', {
    //     confirmButtonText: '确定',
    //     cancelButtonText: '取消',
    //     type: 'warning'
    //   }).then(() => {  //then是个回调函数
    //     var changeStatus = row.status === 1 ? 0 : 1  //当前状态为0时，改变状态为1；
    //     axios.post(`/admin/employee/status/${changeStatus}?id=${row.id}`).then(res => {
    //       if(res.data.code === 1){
    //         this.$message.success('分类状态修改成功！')
    //         this.pageQuery();  //重新进行分页查询
    //       }
    //     })
    //   }).catch(err =>{return})
        
      
    // },
    //删除分类
    handleDeleteAdvertisement(row){
      //弹出确认提示框
      this.$confirm('确认要删除当前广告吗, 是否继续?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {  
        var changeStatus = row.status === 1 ? 0 : 1  //当前状态为0时，改变状态为1；
        axios.delete(`/admin/advertisement?id=${row.id}`).then(res => {
          if(res.data.code === 1){
            this.$message.success('广告删除成功！')
            this.pageQuery();  //重新进行分页查询
          }
        })
      }).catch(err =>{return})
    },
    addGoodstype(st){
      //判断是添加还是修改操作
      if(st === 'add'){
        this.$router.push('/admin/advertisement/add')
      }else{
        this.$router.push({path: '/admin/advertisement/add',query: {id: st}})
      }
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