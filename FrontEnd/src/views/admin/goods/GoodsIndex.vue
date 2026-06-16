<template>
  <div >
    <div class="container">
      <div class="tableBar">
        <label style="font-size:16px">商品名称：</label>
        <el-input v-model="name" placeholder="请填写商品名称" style="width:13%"/>
        <label style="margin-right: 10px;font-size:16px">&emsp;商品分类：</label>
        <el-select v-model="categoryId"
                   style="width: 13%"
                   placeholder="请选择">
            
          <el-option v-for="item in goodsCategoryList"
                     :key="item.value"  
                     :label="item.label"
                     :value="item.value" />
        </el-select>

        <label style="margin-right: 10px;font-size:16px">&emsp;售卖状态：</label>
        <el-select v-model="goodsStatus"
                   style="width: 13%"
                   placeholder="请选择">
                   
          <el-option v-for="item in saleStatus"
                     :key="item.value"
                     :label="item.label"
                     :value="item.value" />
        </el-select>

        <el-button type="primary" style="margin-right: 10px;" @click="pageQuery()">查询</el-button>

        <span class="redBug" style="margin-left: 80px;"
                @click="handleDelete('批量', null)">批量删除</span>
        <el-button type="primary" style="float:right;" @click="addGoodstype('add')">+新增商品</el-button>
      </div>
      <el-table
        :data="records"
        
        stripe
        @selection-change="handleSelectionChange"
        style="width: 100%; margin-top: 5%">

        <el-table-column type="selection"
                         width="25" />
        <el-table-column prop="name"
                         label="商品名称" />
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
        <el-table-column prop="categoryId" label="商品分类">
          <template slot-scope="scope">
            {{ getCategoryName(scope.row.categoryId) }}
          </template>
        </el-table-column>
        <el-table-column label="售价">
          <template slot-scope="scope">
            <span style="margin-right: 10px">￥{{ (scope.row.price ).toFixed(2)*100/100 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="商品状态">
          <template slot-scope="scope">
            <div>{{ String(scope.row.status) === '0' ? '停售' : '启售' }}</div>
          </template>
          
        </el-table-column>
        <el-table-column prop="updateTime" label="最后操作时间" />
        <el-table-column label="操作" width="160" align="center">
          <template slot-scope="scope">
            <el-button type="text" size="small" class="blueBug" @click="addGoodstype(scope.row.id)"> 
              修改
            </el-button>
            <el-button type="text" size="small" class="redBug" @click="handleDelete('单删',scope.row.id)"> 
              删除
            </el-button>
            <el-button :disabled="scope.row.username === 'admin'" 
              type="text" size="small"  
              :class="{ 'blueBug': scope.row.status === '0', 'redBug': scope.row.status === '1' }"
              @click="handleStartOrStop(scope.row)" >
                {{ String(scope.row.status) === '1' ? '禁售' : '启售' }}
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
      name: '',  //商品名称
      checkList: [],
      goodsCategoryList: [],
      categoryId: '',
      goodsStatus: '',
      page: 1,  //页码
      pageSize: 4,  //页面大小
      total: 0,  //总记录数
      records: [],  //当前页要展示的数据集合
      saleStatus: [
        {
          value: 0,
          label: '停售'
        },
        {
          value: 1,
          label: '启售'
        }
      ]
    };
  },
  created() {
    // 在组件创建时自动触发查询操作
    this.pageQuery();
    this.getGoodsCategoryList();
  },
  methods:{
    getCategoryName(categoryId) {
      switch (categoryId) {
        case 1:
          return '数码家电';
        case 2:
          return '时尚服饰';
        case 3:
          return '家居用品';
        case 4:
          return '健康保健';
        case 5:
          return '运动户外';
        case 6:
          return '玩具游戏';
        default:
          return '未知分类';
      }
    },
    //分页查询
    pageQuery(){
      const params = {name:this.name, page:this.page, pageSize:this.pageSize,categoryId: this.categoryId,status: this.goodsStatus}
      //发送axios请求，访问后端服务，获取分页数据
      axios.get('/admin/goods/page',{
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
    getGoodsCategoryList() {
    axios.get('admin/category/list?type=1')
      .then(res => {
        if (res && res.data && res.data.code === 1) {
          this.goodsCategoryList = res.data.data.map(category => ({
          label: category.name,
          value: category.id
        }));
          console.log(this.goodsCategoryList)
        }
      })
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
    //启用禁用商品
    handleStartOrStop(row){
      //弹出确认提示框
      this.$confirm('确认要修改当前商品的状态吗, 是否继续?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {  //then是个回调函数
        var changeStatus = row.status === 1 ? 0 : 1  //当前状态为0时，改变状态为1；
        axios.post(`/admin/goods/status/${changeStatus}?id=${row.id}`).then(res => {
          if(res.data.code === 1){
            this.$message.success('商品状态修改成功！')
            this.pageQuery();  //重新进行分页查询
          }
        })
      }).catch(err =>{return})
    },

    //添加(st = 'add')/修改(st = 'id')商品
    addGoodstype(st){
      //判断是添加还是修改操作
      if(st === 'add'){
        this.$router.push('/admin/goods/add')
      }else{

        this.$router.push({path: '/admin/goods/add',query: {id: st}})
      }
      
    },
    
    // 删除
    handleDelete(type, id) {
      if (type === '批量' && id === null) {
        if (this.checkList.length === 0) {
          return this.$message.error('请选择删除对象')
        }
      }
      this.$confirm('确认删除该商品, 是否继续?', '确定删除', {
        confirmButtonText: '删除',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        var params = type === '批量' ? this.checkList : [id]
        axios.delete('/admin/goods', { params: { ids: params.join(',') } })
          .then(res => {
            if (res && res.data && res.data.code === 1) {
              this.$message.success('删除成功！')
              this.pageQuery()  //重新加载数据
            } else {
              this.$message.error(res.data.msg)
            }
          })
          .catch(err => {
            this.$message.error('请求出错了：' + err.message)
          })
      })
    },
    handleUpdateGoods(row){
      //跳转到修改页面，通过地址栏传递参数
      if(row.username === 'admin'){
        this.$message.error('admin为系统的管理员账号，不能修改!')
        return
      }

      this.$router.push({
        path: '/goods/add',
        query: {id: row.id}
      })
    },
    //全部操作
    handleSelectionChange(val){
      let checkArr = []
      val.forEach((n) => {
        checkArr.push(n.id)
      })
      this.checkList = checkArr
    },
    //判断按钮的状态（禁用or启用）
    getStatusClass(status) {
      return String(status) === '0' ? 'redBug' : 'blueBug';
    },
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





