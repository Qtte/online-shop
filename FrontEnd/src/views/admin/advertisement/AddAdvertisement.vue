<template>
  <div>
    <div style="text-align: left">
      <el-form ref="ruleForm" :model="ruleForm" :rules="rules" :inline="true">
        <div>
          <el-form-item label="广告名称:" prop="name">
            <el-input
              v-model="ruleForm.name"
              placeholder="请填写广告名称"
              maxlength="20"
            /> </el-form-item
          ><br />
          <el-form-item label="图片上传:" prop="image">
            <el-upload
              ref="uploadfiles"
              :file-list="fileList"
              :accept="type"
              action="/api/admin/common/upload"
              :on-success="handleAvatarSuccess"
              :on-error="handleError"
              :before-upload="beforeAvatarUpload"
              :headers="headers"
              class="upload-container"
            >
              <div
                class="upload-container"
                @mouseenter="handleMouseEnter"
                @mouseleave="handleMouseLeave"
              >
                <img v-if="imageUrl" :src="imageUrl" class="avatar" />
                <i v-else class="el-icon-plus avatar-uploader-icon" />
                <span v-if="showActions" class="el-upload-list__item-actions">
                  <div class="action-row">
                    <span class="el-upload-span" @click.stop="oploadImgDel"
                      >删除图片</span
                    >
                  </div>
                  <div class="action-row">
                    <span class="el-upload-span">重新上传</span>
                  </div>
                </span>
              </div>
            </el-upload> </el-form-item
          ><br />
        </div>

        <div class="subBox address">
          <el-button @click="back()">取消</el-button>
          <el-button
            type="primary"
            :class="{ continue: actionType === 'add' }"
            @click="submitForm('ruleForm')"
            >保存</el-button
          >
          <el-button
            v-if="actionType == 'add'"
            type="primary"
            @click="submitForm('ruleForm', 'goAnd')"
            >保存并继续添加</el-button
          >
        </div>
      </el-form>
    </div>
  </div>
</template>

<script>
import axios from "@/api/axios.ts";
export default {
  data() {
    return {
      textarea: "",
      imageUrl: "", //用于显示图片的 URL
      actionType: "", //操作类型：修改/新增
      showActions: false, // 控制是否显示删除和重新上传按钮
      fileList: [], // 文件列表,el-upload 组件会默认将已选择的文件存储在内部的 fileList 中
      size: 2, //图片大小(MB)
      // headers: {token: getToken()}

      ruleForm: {
        name: "",
        id: "",
        image: "",
      },
    };
  },

  created() {
    console.log(this.$route.query.id);
    this.actionType = this.$route.query.id ? "update" : "add"; //判断是修改还是新增操作
    if (this.actionType === "update") {
      //如果是修改操作，先将广告信息回显
      this.queryAdvertisementById();
    }
  },

  methods: {
    //查询广告
    queryAdvertisementById() {
      if (this.actionType === "update") {
        //修改操作，需要根据id查询广告信息用于页面回显
        var id = this.$route.query.id;
        axios.get(`/admin/advertisement/${id}`).then((res) => {
          if (res.data.code === 1) {
            this.ruleForm = res.data.data;
            this.imageUrl = res.data.data.image;
          }
        });
      }
    },
    back() {
      //点击返回按钮后，返回商品页面
      this.$router.push("/admin/advertisement");
    },
    submitForm(formName, st) {
      //提交表单
      this.$refs[formName].validate((valid) => {
        console.log(valid, "valid");
        if (valid) {
          if (!this.ruleForm.image)
            return this.$message.error("广告图片不能为空");
          let params = { ...this.ruleForm }; //表单数据
          if (this.actionType == "add") {
            //新增广告操作
            delete params.id; //删除广告主键值（由后端自动生成）
            axios
              .post("/admin/advertisement", params)
              .then((res) => {
                if (res.data.code === 1) {
                  this.$message.success("广告添加成功！");
                  this.fileList = [];
                  if (!st) {
                    //st没有值，表明是保存操作，修改成功就返回广告页面
                    this.$router.push("/admin/advertisement");
                  } else {
                    //st有值，表明是保存并继续添加操作，新增成功后可以继续新增广告，此时先将原有的数据清除
                    this.fileList = [];
                    this.imageUrl = "";
                    this.ruleForm = {
                      name: "",
                      id: "",
                      image: "",
                    };
                  }
                } else {
                  //添加失败，返回错误信息
                  this.$message.error(res.data.desc || res.data.msg);
                }
              })
              .catch((err) => {
                //axios请求出现异常
                this.$message.error("请求出错了：" + err.message);
              });
          } else {
            //修改广告操作
            axios
              .put("/admin/advertisement/", params)
              .then((res) => {
                if (res && res.data && res.data.code === 1) {
                  this.$router.push("/admin/advertisement/");
                  this.$message.success("广告修改成功！");
                } else {
                  this.$message.error(res.data.desc || res.data.msg);
                }
              })
              .catch((err) => {
                this.$message.error("请求出错了：" + err.message);
              });
          }
        } else {
          return false;
        }
      });
    },
    handleError(err, file, fileList) {
      //图片上传失败
      console.log(err, file, fileList, "handleError");
      this.$message({
        message: "图片上传失败",
      });
    },

    handleAvatarSuccess(response, file, fileList) {
      this.imageUrl = response.data;
      this.ruleForm.image = response.data;
      // 仅保留最新上传的文件
      this.fileList = [{ name: file.name, url: this.imageUrl }];
    },
    imageChange(value) {
      this.ruleForm.image = value;
    },
    handleMouseEnter() {
      if (this.imageUrl) {
        this.showActions = true;
      }
    },
    handleMouseLeave() {
      this.showActions = false;
    },
    oploadImgDel() {
      this.imageUrl = "";
      this.ruleForm.image = "";
      this.fileList = [];
    },
    beforeAvatarUpload(file) {
      const isLt2M = file.size / 1024 / 1024 < this.size;
      if (!isLt2M) {
        this.$message({
          message: `上传文件大小不能超过${this.size}M!`,
        });
        return false;
      }
    },
  },
  computed: {
    //定义根据组件的data属性计算得到的属性,这些属性的值会根据其依赖的data属性的变化而自动更新
    rules() {
      return {
        name: [
          {
            required: true,
            validator: (rule, value, callback) => {
              if (!value) {
                callback(new Error("请输入商品名称"));
              } else {
                const reg = /^([A-Za-z0-9\u4e00-\u9fa5]){2,20}$/;
                if (!reg.test(value)) {
                  callback(new Error("商品名称输入不符，请输入2-20个字符"));
                } else {
                  callback();
                }
              }
            },
            trigger: "blur",
          },
        ],
        image: {
          required: true,
          message: "商品图片不能为空",
        },
      };
    },
  },
};
</script>
<style>
.upload-container {
  position: relative;
}

.el-upload-list__item-actions {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: rgba(255, 255, 255, 0.7);
  padding: 5px;
  display: block;
  justify-content: space-between;
  align-items: center;
}

.form-item {
  display: flex;
  align-items: center; /* 垂直方向上居中对齐 */
}

.avatar {
  max-width: 150%;
  max-height: 150px;
}
</style>
