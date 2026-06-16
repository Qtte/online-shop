<template>
  
  <div>
    <!-- 购物车列表 -->
    <el-card v-for="(item, index) in cart" :key="index" style="margin-bottom: 5px">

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

        <!-- '+' 按钮 -->
        <el-col :span="2">
          <el-button type="text" @click="add(item)" style="color: blue; font-size: medium;">增加</el-button>
          <el-button type="text" @click="reduce(item)" style="color: red; font-size: medium;">减少</el-button> 
        </el-col>

    
      </el-row>
    </el-card>

    <!-- 显示按钮的条件：购物车不为空时 -->
    <div v-if="cart.length > 0">
      <!-- 购物车总价 -->
      <span>购物车总价: {{ calculateTotalPrice }} 元</span>
      <!-- 支付按钮 -->
      <el-button type="primary" @click="pay" style="margin-left:30px;margin-top:30px">支付</el-button>

      <!-- 清空购物车按钮 -->
      <el-button type="danger" @click="clearCart" style="margin-top:30px">清空购物车</el-button>
    </div>
    <!-- 如果购物车为空，可以添加一些提示或其他内容 -->
    <div v-else>
      <p>购物车空空如也</p>
    </div>

  <!-- 支付对话框 -->
    <el-dialog
      title="选择收货地址"
      :visible.sync="showDialog"
      width="50%"
      @close="showDialog = false"
    >
      <!-- 在这里添加展示用户地址的内容 -->
      <el-table :data="addresses" style="width: 100%" ref="tableData"
      @row-click="handleRowClick">
        <el-table-column label="" width="65">
          <template slot-scope="scope">
            <el-radio class="radio" v-model="selectedAddress" :label="scope.$index">&nbsp;</el-radio>
          </template>
        </el-table-column>
        <el-table-column prop="id" v-if="false"></el-table-column>
        <el-table-column prop="consignee" label="收货人"></el-table-column>
        <el-table-column prop="phone" label="联系电话"></el-table-column>
        <el-table-column prop="provinceName" label="省份"></el-table-column>
        <el-table-column prop="cityName" label="城市"></el-table-column>
        <el-table-column prop="districtName" label="区县"></el-table-column>
        <el-table-column prop="detail" label="详细地址"></el-table-column>
      </el-table>
      
      <!-- 新增收货地址按钮 -->
      <el-button type="primary" @click="addAddress">新增收货地址</el-button>
      <!-- 支付按钮 -->
      <el-button type="primary" @click="handlePayment">支付</el-button>
    </el-dialog>

    <!-- 收货地址对话框 -->
    <el-dialog
      title="新增收货地址"
      :visible.sync="showAddressDialog"
      width="50%"
      @close="showAddressDialog = false"
    >
      <!-- 收货地址表单 -->
      <el-form :model="addressForm" ref="addressForm" :rules="addressRules">
        <el-form-item label="收货人" prop="consignee">
          <el-input v-model="addressForm.consignee"></el-input>
        </el-form-item>

        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="addressForm.phone"></el-input>
        </el-form-item>

        <el-form-item label="收货地址(省份/城市/县区)">    
          <el-cascader
          size="large"
          :options="options"
          v-model="selectedOptions">
        </el-cascader>
        </el-form-item>

        <el-form-item label="详细地址" prop="detail">
      <el-input v-model="addressForm.detail"></el-input>
    </el-form-item>

        <!-- 确定和取消按钮 -->
        <el-form-item>
          <el-button type="primary" @click="confirmAddress('addressForm')">确定</el-button>
          <el-button @click="cancelAddress">取消</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script>
import { regionData, codeToText, TextToCode } from 'element-china-area-data'
import axios from '@/api/axios.ts'

export default {
  data() {
    return {
      cart: [], // 购物车信息
      addresses: [], // 用户的收货地址列表
      showDialog: false, // 控制地址对话框显示与隐藏
      selectedAddress: null, // 保存选中的收货地址的编号
      totalPrice: null,  // 商品总价
      showAddressDialog: false,  // 新增收货地址的对话框
      options: regionData ,  // 区域信息
      selectedOptions: [],

      addressForm: {
        consignee: '',
        phone: '',
        provinceName: '',
        cityName: '',
        districtName: '',
        detail: '',
      },
      addressRules: {
        consignee: [
          { required: true, message: '请输入收货人', trigger: 'blur' },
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
        detail: [
          { required: true, message: '请输入详细地址', trigger: 'blur' },
        ],
      },
    };
  },
  mounted() {
  this.getCart();
  this.getUserAddresses();
},
  computed: {
    calculateTotalPrice() {
      return this.cart.reduce((total, item) => total + item.amount * item.number, 0);
    },
  },
  methods: {
    // 处理新增收货地址逻辑
    addAddress() {
      
      this.showAddressDialog = true;
    },
    // 处理确定新增收货地址逻辑
    confirmAddress(formName) {
      this.$refs[formName].validate((valid) => {
        if(valid){  //校验通过
          this.addressForm.provinceName = codeToText[this.selectedOptions[0]];
          this.addressForm.cityName = codeToText[this.selectedOptions[1]];
          this.addressForm.districtName = codeToText[this.selectedOptions[2]];
          //发送新增地址请求
          axios.post('/user/addressBook',this.addressForm)
            .then(res =>{
              this.$message.success('添加成功');
              //重新加载数据
              this.getUserAddresses(); 
              this.showAddressDialog = false;  // 关闭新增收货地址对话框
            }).catch(msg =>{
              this.$message.error(msg)
            })
        }
      })
    },
    cancelAddress() {
      // 清空表单数据
      this.addressForm.consignee = ''
      this.addressForm.phone = ''
      this.addressForm.province = ''
      this.addressForm.city = ''
      this.addressForm.district = ''
      this.addressForm.detail = ''
      // 关闭新增收货地址对话框
      this.showAddressDialog = false;  
    },
     getCart(){
      console.log('刷新购物车')
      axios.get('/user/cart/list')
      .then(res =>{
        this.cart = res.data.data
      })
      
    },
    getUserAddresses() {
      axios.get('/user/addressBook/list')
        .then(res => {
          this.addresses = res.data.data;
        })
        .catch(err => {
          console.error('获取用户地址失败：', err);
        });
    },
    // 处理支付逻辑
    pay() {
      // 弹出对话框
      this.showDialog = true;
    },
    handlePayment(){
      // 获取勾选的收货地址
      if (this.selectedAddress == null){
        this.$message.warning('请先选择收货地址');
        return;
      }
      //获取选中地址的id
      const selectedAddressId = this.addresses[this.selectedAddress].id;
      //订单总价
      var totalPrice = this.totalCartPrice;

      const params = {addressId: selectedAddressId, amount: this.calculateTotalPrice}
      //添加新的订单
      axios.post('/common/order/submit',params)
        .then(res => {
          this.$message.success('支付成功')
          //清空购物车
          axios.delete('user/cart/clean');
          //重新加载购物车
          this.getCart();
        })
      // 关闭对话框
      this.showDialog = false;
    },
    // 添加商品
    add(item) {
      var params = {goodsId: item.goodsId};
      axios.post('user/cart/add',params)
        .then(res => {
          this.$message.success('操作成功');
          //重新加载数据
          this.getCart();
        })
    },
    handleRowClick(row) {
      this.selectedAddress = this.addresses.indexOf(row);
      this.selectedAddressId = row.id;
    },
    // 删除商品
    reduce(item) {
      var params = {goodsId: item.goodsId};
      axios.post('user/cart/sub',params)
        .then(res => {
          this.$message.success('操作成功');
          //重新加载数据
          this.getCart();
      })
    },
    // 清空购物车逻辑
    clearCart() {
      this.$confirm('确认要清空购物车, 是否继续?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      .then(() => {
        axios.delete('user/cart/clean')
          .then(res => {
            this.$message.success('成功清空购物车！');
            this.cart = [];
          })
          .catch(err => {
            // axios请求出现异常
            this.$message.error('请求出错了：' + err.message);
          });
      })
      .catch(() => {
        // 用户点击取消
        return;
      });
    },
  }
}
</script>

<style>

</style>
