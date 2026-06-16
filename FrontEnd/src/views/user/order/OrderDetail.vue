<template>
  <div v-if="orderDetail.length > 0">
    <!-- 收货地址 -->
    <el-card>
    <el-row style="margin-bottom: 10px">
      
        <div style="text-align: left;">
          收件人：{{ addressForm.consignee }}<br>
          手机号码：{{ addressForm.phone }}<br>
          区域：{{ addressForm.provinceName }} {{ addressForm.cityName }} {{ addressForm.districtName }}<br>
          详细地址：{{ addressForm.detail }}
        </div>
      
    </el-row>
  </el-card>
    <el-card v-for="(item, index) in orderDetail" :key="index" style="margin-bottom: 5px">
      <el-row>
        <!-- 商品图片 -->
        <el-col :span="4">
          <el-image :src="item.image" style="width: 80px; height: 80px;"></el-image>
        </el-col>

        <!-- 商品名字 -->
        <el-col :span="4">{{ item.name }}</el-col>

        <!-- 商品数量 -->
        <el-col :span="4">数量: {{ item.number }}</el-col>

        <!-- 商品总价 -->
        <el-col :span="4" >总价: {{ item.amount * item.number }}元</el-col>

      </el-row>
    </el-card>
    <el-button type="primary" icon="el-icon-arrow-left" style="margin-top: 10px;" @click="back()">返回</el-button>

  </div>
</template>

<script>
import axios from '@/api/axios.ts'
export default {
  data(){
    return{
      orderDetail: [],
      addressId:'',  // 订单关联的地址id

      addressForm: {
        userId: '',  //用户id
        consignee: '',
        phone: '',
        provinceName: '',
        cityName: '',
        districtName: '',
        detail: '',
      }
    }
  },
  async created(){
    await this.getOrderDetail();
    await this.getUserAddresses();
  },
  methods: {
    async getOrderDetail(){
      var id = this.$route.query.orderId
      const params = {orderId: id}
      await axios.get('/common/order_detail',{params})
        .then(res => {
          this.orderDetail = res.data.data
        })
    },
    async getUserAddresses() {
      var id = this.$route.query.addressId;
      axios.get(`/user/addressBook/${id}`,)
        .then(res => {
          this.addressForm = res.data.data;
        })
        .catch(err => {
          console.error('获取用户地址失败：', err);
        });
    },
    back(){
      //type : 哪一端发来查看订单明细的请求
      var type = this.$route.query.type;
      if(type === 'admin'){
        this.$router.push('/admin/order')
      }else{
        this.$router.push('/user/order')
      }
    }
  },
  
}
</script>

<style>

</style>