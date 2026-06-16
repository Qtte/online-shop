<template>
  <el-container style="height: 100vh;">
    <el-header>贝克购物商城</el-header>
    <el-container>
      <el-aside width="200px " style="color:rgb(51,56,70);">
        <router-link to="/admin/goods" class="menu-link">商品管理</router-link><br>
        <router-link to="/admin/employee" class="menu-link">员工管理</router-link><br>
        <router-link to="/admin/category" class="menu-link">分类管理</router-link><br>
        <router-link to="/admin/order" class="menu-link">订单管理</router-link><br>
        <router-link to="/admin/advertisement" class="menu-link">广告管理</router-link><br>
      </el-aside>
      <el-main style="height: 100%;">
        <transition name="fade" mode="out-in">
          <!-- 视图占位符 -->
          <router-view/>
        </transition>
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
export default {

}
</script>

<style>
  .el-header, .el-footer {
    background-color: #B3C0D1;
    color: #333;
    text-align: center;
    line-height: 60px;
  }
  
  .el-aside {
    background-color: #D3DCE6;
    color: #333;
    text-align: center;
    line-height: 50px;
  }
  
  .el-main {
    background-color: #E9EEF3;
    color: #333;
    text-align: center;
    height: 100%;
  }
  
  body > .el-container {
    margin-bottom: 40px;
  }
  
  .el-container:nth-child(5) .el-aside,
  .el-container:nth-child(6) .el-aside {
    line-height: 260px;
  }
  
  .el-container:nth-child(7) .el-aside {
    line-height: 320px;
  }
  
  .fade-enter-active, .fade-leave-active {
    transition: opacity 0.5s;
  }
  .fade-enter, .fade-leave-to /* .fade-leave-active in <2.1.8 */ {
    opacity: 0;
  }

  /* 添加样式以缩小侧边栏的每个单元格 */
  .menu-link {
    display: block;
    padding: 15px; /* 调整 padding 的值来控制单元格大小 */
    text-decoration: none;
    color: inherit;
    margin: 0; /* 添加这一行来去掉默认的外边距 */
    line-height: 50px; /* 与 .el-aside 的行高一致，以便两个元素之间没有额外间距 */
  }

      /* 设置选中状态的样式 */
  .el-aside .menu-link.router-link-exact-active {
    background-color: #fff; /* 选中时的背景颜色 */
    color: #333; /* 选中时的文字颜色 */
  }

  .menu-link:last-child {
    margin-bottom: -1px; /* 负 margin 以减小最后一个元素的下外边距 */
  }
</style>
