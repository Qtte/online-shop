<template>
  <div class="order-page">
    <div class="page-header">
      <div>
        <div class="page-title">订单管理</div>
        <div class="page-subtitle">按状态完成接单、发货和详情查看</div>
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
      <el-table-column label="操作" min-width="260" align="center">
        <template slot-scope="scope">
          <el-button type="text" @click="viewDetails(scope.row)">查看详情</el-button>
          <el-button
            v-if="canAccept(scope.row)"
            type="text"
            class="primary-action"
            @click="acceptOrder(scope.row)"
          >
            接单
          </el-button>
          <el-button
            v-if="canDelivery(scope.row)"
            type="text"
            class="success-action"
            @click="deliveryOrder(scope.row)"
          >
            发货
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
        path: "/admin/order_detail",
        query: { orderId: row.id, addressId: row.addressId, type: "admin" },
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
    canAccept(row) {
      return row.status === 2;
    },
    canDelivery(row) {
      return row.status === 3;
    },
    acceptOrder(row) {
      this.$confirm(`确认接收订单 ${row.number} 吗？`, "接单确认", {
        confirmButtonText: "接单",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(() =>
          axios.put("/common/order", null, {
            params: { id: row.id },
          })
        )
        .then((res) => {
          if (res?.data?.code !== 1) {
            throw new Error(res?.data?.msg || "接单失败");
          }
          this.$message.success("接单成功");
          this.getOrder();
        })
        .catch((err) => {
          if (err === "cancel") {
            return;
          }
          this.$message.error(err?.message || "接单失败，请稍后重试");
        });
    },
    deliveryOrder(row) {
      this.$confirm(`确认订单 ${row.number} 已发货吗？`, "发货确认", {
        confirmButtonText: "发货",
        cancelButtonText: "取消",
        type: "success",
      })
        .then(() =>
          axios.post("/common/order/delivery", null, {
            params: { orderId: row.id },
          })
        )
        .then((res) => {
          if (res?.data?.code !== 1) {
            throw new Error(res?.data?.msg || "发货失败");
          }
          this.$message.success("发货成功");
          this.getOrder();
        })
        .catch((err) => {
          if (err === "cancel") {
            return;
          }
          this.$message.error(err?.message || "发货失败，请稍后重试");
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

.success-action {
  color: #67c23a;
}
</style>
