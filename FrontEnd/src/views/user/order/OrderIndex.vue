<template>
  <div class="order-page">
    <div class="page-header">
      <div>
        <div class="page-title">我的订单</div>
        <div class="page-subtitle">按订单状态完成支付、取消、退款和确认收货</div>
      </div>
      <el-button icon="el-icon-refresh" @click="getOrder">刷新</el-button>
    </div>

    <el-table :data="orders" style="width: 100%" v-loading="loading" empty-text="暂无订单">
      <el-table-column label="订单号" prop="number" min-width="180" />
      <el-table-column label="订单状态" min-width="120" align="center">
        <template slot-scope="scope">
          <el-tag :type="statusTagType(scope.row.status)" size="small">
            {{ renderStatus(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="下单时间" prop="orderTime" min-width="180" align="center" />
      <el-table-column label="订单金额" min-width="120" align="center">
        <template slot-scope="scope">
          {{ scope.row.amount }} 元
        </template>
      </el-table-column>
      <el-table-column label="收货人" prop="consignee" min-width="120" align="center" />
      <el-table-column label="操作" min-width="320" align="center">
        <template slot-scope="scope">
          <el-button type="text" @click="viewDetails(scope.row)">查看详情</el-button>
          <el-button
            v-if="canPay(scope.row)"
            type="text"
            class="primary-action"
            @click="handlePay(scope.row)"
          >
            模拟支付
          </el-button>
          <el-button
            v-if="canCancel(scope.row)"
            type="text"
            class="danger-action"
            @click="handleCancel(scope.row)"
          >
            取消订单
          </el-button>
          <el-button
            v-if="canRefund(scope.row)"
            type="text"
            class="warning-action"
            @click="handleRefund(scope.row)"
          >
            申请退款
          </el-button>
          <el-button
            v-if="canComplete(scope.row)"
            type="text"
            class="success-action"
            @click="handleComplete(scope.row)"
          >
            确认收货
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
import axios from "@/api/axios.ts";

const STATUS_MAP = {
  1: "待支付",
  2: "待接单",
  3: "已接单",
  4: "配送中",
  5: "已完成",
  6: "已取消",
};

export default {
  data() {
    return {
      orders: [],
      loading: false,
    };
  },
  created() {
    this.getOrder();
  },
  methods: {
    getOrder() {
      this.loading = true;
      axios
        .get("/common/order")
        .then((res) => {
          this.orders = res.data.data || [];
        })
        .finally(() => {
          this.loading = false;
        });
    },
    viewDetails(row) {
      this.$router.push({
        path: "/user/order_detail",
        query: { orderId: row.id, addressId: row.addressId, type: "user" },
      });
    },
    renderStatus(status) {
      return STATUS_MAP[status] || "未知状态";
    },
    statusTagType(status) {
      if (status === 1) return "warning";
      if (status === 2 || status === 3) return "";
      if (status === 4) return "primary";
      if (status === 5) return "success";
      if (status === 6) return "info";
      return "info";
    },
    canPay(row) {
      return row.status === 1;
    },
    canCancel(row) {
      return row.status === 1;
    },
    canRefund(row) {
      return row.status === 2 || row.status === 3;
    },
    canComplete(row) {
      return row.status === 4;
    },
    handlePay(row) {
      this.$confirm(`确认支付订单 ${row.number} 吗？`, "模拟支付", {
        confirmButtonText: "支付",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(() =>
          axios.post("/common/payment/notify", null, {
            params: { orderId: row.id },
          })
        )
        .then((res) => {
          if (res?.data?.code !== 1) {
            throw new Error(res?.data?.msg || "支付失败");
          }
          this.$message.success("支付成功");
          this.getOrder();
        })
        .catch((err) => {
          if (err === "cancel") {
            return;
          }
          this.$message.error(err?.message || "支付失败，请稍后重试");
        });
    },
    handleCancel(row) {
      this.$prompt("请输入取消原因", "取消订单", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        inputPlaceholder: "例如：临时不需要了",
        inputValue: "用户取消订单",
      })
        .then(({ value }) =>
          axios.post("/common/order/cancel", null, {
            params: { orderId: row.id, reason: value || "用户取消订单" },
          })
        )
        .then((res) => {
          if (res?.data?.code !== 1) {
            throw new Error(res?.data?.msg || "取消订单失败");
          }
          this.$message.success("订单已取消");
          this.getOrder();
        })
        .catch((err) => {
          if (err === "cancel") {
            return;
          }
          this.$message.error(err?.message || "取消订单失败，请稍后重试");
        });
    },
    handleRefund(row) {
      this.$prompt("请输入退款原因", "申请退款", {
        confirmButtonText: "提交",
        cancelButtonText: "取消",
        inputPlaceholder: "例如：下错单了",
        inputValue: "用户申请退款",
      })
        .then(({ value }) =>
          axios.post("/common/order/refund", null, {
            params: { orderId: row.id, reason: value || "用户申请退款" },
          })
        )
        .then((res) => {
          if (res?.data?.code !== 1) {
            throw new Error(res?.data?.msg || "退款申请失败");
          }
          this.$message.success("退款申请已提交");
          this.getOrder();
        })
        .catch((err) => {
          if (err === "cancel") {
            return;
          }
          this.$message.error(err?.message || "退款申请失败，请稍后重试");
        });
    },
    handleComplete(row) {
      this.$confirm(`确认订单 ${row.number} 已收货吗？`, "确认收货", {
        confirmButtonText: "确认收货",
        cancelButtonText: "取消",
        type: "success",
      })
        .then(() =>
          axios.post("/common/order/complete", null, {
            params: { orderId: row.id },
          })
        )
        .then((res) => {
          if (res?.data?.code !== 1) {
            throw new Error(res?.data?.msg || "确认收货失败");
          }
          this.$message.success("确认收货成功");
          this.getOrder();
        })
        .catch((err) => {
          if (err === "cancel") {
            return;
          }
          this.$message.error(err?.message || "确认收货失败，请稍后重试");
        });
    },
  },
};
</script>

<style scoped>
.order-page {
  padding: 8px 0 24px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.page-subtitle {
  margin-top: 6px;
  color: #909399;
  font-size: 13px;
}

.primary-action {
  color: #409eff;
}

.danger-action {
  color: #f56c6c;
}

.warning-action {
  color: #e6a23c;
}

.success-action {
  color: #67c23a;
}
</style>
