<template>
  <div class="first-page">
    <el-carousel
      indicator-position="outside"
      height="300px"
      class="hero-carousel"
    >
      <el-carousel-item
        v-for="item in advertisement"
        :key="item.id || item.image"
      >
        <img :src="item.image" alt="carousel-image" class="hero-image" />
      </el-carousel-item>
    </el-carousel>

    <div class="section-header">
      <div>
        <div class="section-title">热销推荐</div>
        <div class="section-desc">先逛热门商品，再决定要不要直接下单</div>
      </div>
    </div>

    <el-row v-if="goods.length > 0" :gutter="16">
      <el-col
        v-for="product in goods"
        :key="product.id"
        :span="6"
        class="goods-col"
      >
        <el-card shadow="hover" class="goods-card">
          <el-image class="goods-image" :src="product.image" fit="cover">
            <div slot="error" class="image-slot">
              <img
                src="./../../../assets/noImg.png"
                alt="no image"
                class="fallback-image"
              />
            </div>
          </el-image>
          <div class="goods-name">{{ product.name }}</div>
          <div class="goods-price">￥{{ product.price }}</div>
          <div class="goods-actions">
            <el-button type="primary" size="small" @click="buyProduct(product)"
              >购买</el-button
            >
            <el-button
              type="success"
              size="small"
              plain
              @click="addToCart(product)"
              >加入购物车</el-button
            >
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-empty v-else description="暂无推荐商品" />

    <el-dialog
      title="选择收货地址"
      :visible.sync="showDialog"
      width="50%"
      @close="closeBuyDialog"
    >
      <el-table
        :data="addresses"
        style="width: 100%"
        @row-click="handleRowClick"
      >
        <el-table-column label="" width="65">
          <template slot-scope="scope">
            <el-radio v-model="selectedAddress" :label="scope.$index"
              >&nbsp;</el-radio
            >
          </template>
        </el-table-column>
        <el-table-column prop="consignee" label="收货人" />
        <el-table-column prop="phone" label="联系电话" />
        <el-table-column prop="provinceName" label="省份" />
        <el-table-column prop="cityName" label="城市" />
        <el-table-column prop="districtName" label="区县" />
        <el-table-column prop="detail" label="详细地址" />
      </el-table>

      <div class="buy-panel">
        <div v-if="selectedProduct" class="buy-summary">
          <span>{{ selectedProduct.name }}</span>
          <span class="buy-summary-price"
            >单价 ￥{{ selectedProduct.price }}</span
          >
        </div>
        <div class="buy-count">
          <span>购买数量</span>
          <el-input-number
            v-model="num"
            :min="1"
            :max="10"
            label="购买数量"
            @change="handleChange"
          />
        </div>
      </div>

      <div class="dialog-actions">
        <el-button @click="addAddress">新增收货地址</el-button>
        <el-button type="primary" @click="handlePayment">提交订单</el-button>
      </div>
    </el-dialog>

    <el-dialog
      title="新增收货地址"
      :visible.sync="showAddressDialog"
      width="50%"
      @close="showAddressDialog = false"
    >
      <el-form
        :model="addressForm"
        ref="addressForm"
        :rules="addressRules"
        label-width="110px"
      >
        <el-form-item label="收货人" prop="consignee">
          <el-input v-model="addressForm.consignee" />
        </el-form-item>

        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="addressForm.phone" />
        </el-form-item>

        <el-form-item label="省市区">
          <el-cascader
            size="large"
            :options="options"
            v-model="selectedOptions"
          />
        </el-form-item>

        <el-form-item label="详细地址" prop="detail">
          <el-input v-model="addressForm.detail" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="confirmAddress('addressForm')"
            >确定</el-button
          >
          <el-button @click="cancelAddress">取消</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script>
import { regionData, codeToText } from "element-china-area-data";
import axios from "@/api/axios.ts";

const createAddressForm = () => ({
  consignee: "",
  phone: "",
  provinceName: "",
  cityName: "",
  districtName: "",
  detail: "",
});

export default {
  data() {
    return {
      goods: [],
      selectedProduct: null,
      advertisement: [],
      num: 1,
      addresses: [],
      showDialog: false,
      selectedAddress: null,
      showAddressDialog: false,
      options: regionData,
      selectedOptions: [],
      addressForm: createAddressForm(),
      addressRules: {
        consignee: [
          { required: true, message: "请输入收货人", trigger: "blur" },
        ],
        phone: [
          {
            required: true,
            trigger: "blur",
            validator: (rule, value, callback) => {
              if (value === "" || !/^1(3|4|5|6|7|8)\d{9}$/.test(value)) {
                callback(new Error("请输入正确的手机号"));
                return;
              }
              callback();
            },
          },
        ],
        detail: [
          { required: true, message: "请输入详细地址", trigger: "blur" },
        ],
      },
    };
  },
  created() {
    this.getAdvertisement();
    this.getGoods();
    this.getUserAddresses();
  },
  methods: {
    addAddress() {
      this.showAddressDialog = true;
    },
    confirmAddress(formName) {
      this.$refs[formName].validate((valid) => {
        if (!valid) {
          return;
        }

        this.addressForm.provinceName = codeToText[this.selectedOptions[0]];
        this.addressForm.cityName = codeToText[this.selectedOptions[1]];
        this.addressForm.districtName = codeToText[this.selectedOptions[2]];

        axios.post("/user/addressBook", this.addressForm).then(() => {
          this.$message.success("添加成功");
          this.getUserAddresses();
          this.addressForm = createAddressForm();
          this.selectedOptions = [];
          this.showAddressDialog = false;
        });
      });
    },
    buyProduct(product) {
      this.selectedProduct = product;
      this.selectedAddress = null;
      this.num = 1;
      this.showDialog = true;
    },
    handleChange(value) {
      this.num = value && value > 0 ? value : 1;
    },
    handlePayment() {
      if (!this.selectedProduct) {
        this.$message.warning("请先选择商品");
        return;
      }
      if (this.selectedAddress === null) {
        this.$message.warning("请先选择收货地址");
        return;
      }
      if (!this.num || this.num < 1) {
        this.$message.warning("请选择正确的数量");
        return;
      }

      const selectedAddressId = this.addresses[this.selectedAddress].id;
      const params = {
        addressId: selectedAddressId,
        amount: this.selectedProduct.price * this.num,
        goodsId: this.selectedProduct.id,
        number: this.num,
      };

      axios.post("/common/order/buy", params).then(() => {
        this.$message.success("支付成功");
        this.closeBuyDialog();
      });
    },
    closeBuyDialog() {
      this.showDialog = false;
      this.selectedProduct = null;
      this.selectedAddress = null;
      this.num = 1;
    },
    handleRowClick(row) {
      this.selectedAddress = this.addresses.indexOf(row);
    },
    getUserAddresses() {
      axios
        .get("/user/addressBook/list")
        .then((res) => {
          this.addresses = res.data.data || [];
        })
        .catch((err) => {
          console.error("获取用户地址失败", err);
        });
    },
    cancelAddress() {
      this.addressForm = createAddressForm();
      this.selectedOptions = [];
      this.showAddressDialog = false;
    },
    getAdvertisement() {
      axios.get("/user/advertisement").then((res) => {
        this.advertisement = res.data.data || [];
      });
    },
    getGoods() {
      const params = { page: 1, pageSize: 6, status: 1 };
      axios
        .get("/admin/goods/page", { params })
        .then((res) => {
          if (res.data.code === 1) {
            this.goods = res.data.data.records;
          }
        })
        .catch((err) => {
          this.$message.error(`请求出错：${err.message}`);
        });
    },
    addToCart(product) {
      axios.post("/user/cart/add", { goodsId: product.id }).then(() => {
        this.$message.success("已加入购物车");
      });
    },
  },
};
</script>

<style scoped>
.first-page {
  padding-bottom: 24px;
}

.hero-carousel {
  margin-bottom: 24px;
}

.hero-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 18px;
  text-align: left;
}

.section-title {
  font-size: 22px;
  font-weight: 700;
  color: #303133;
}

.section-desc {
  margin-top: 6px;
  color: #909399;
  font-size: 14px;
}

.goods-col {
  margin-bottom: 16px;
}

.goods-card {
  min-height: 260px;
}

.goods-image {
  width: 100%;
  height: 160px;
  border-radius: 8px;
}

.fallback-image {
  width: auto;
  height: 48px;
  margin-top: 48px;
}

.goods-name {
  margin-top: 12px;
  font-size: 15px;
  color: #303133;
  font-weight: 600;
}

.goods-price {
  margin-top: 8px;
  color: #f56c6c;
  font-size: 16px;
}

.goods-actions {
  display: flex;
  gap: 8px;
  margin-top: 14px;
}

.buy-panel {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 20px 0;
  gap: 16px;
}

.buy-summary {
  display: flex;
  flex-direction: column;
  gap: 6px;
  color: #303133;
}

.buy-summary-price {
  color: #f56c6c;
  font-weight: 600;
}

.buy-count {
  display: flex;
  align-items: center;
  gap: 12px;
}

.dialog-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
