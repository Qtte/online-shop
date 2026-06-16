  <template>
    <div >
      <div style="text-align: left;">
            <el-form ref="ruleForm" :model="ruleForm" :rules="rules" :inline="true">
              <div>
                <el-form-item label="商品名称:" prop="name">
                  <el-input v-model="ruleForm.name" placeholder="请填写商品名称" maxlength="20" />
                </el-form-item>

                <el-form-item label="商品分类:" prop="categoryId">
                  <el-select v-model="ruleForm.categoryId" placeholder="请选择商品分类">
                    <el-option v-for="item in goodsCategoryList" :key="item.value" :label="item.label" :value="item.value" />
                  </el-select>
                </el-form-item>

                <el-form-item label="商品价格:" prop="price">
                  <el-input v-model="ruleForm.price" placeholder="请设置商品价格" />
                </el-form-item><br>

                <el-form-item label="图片上传:" prop="image">
                  <el-upload ref="uploadfiles" :file-list="fileList" :accept="type" action="/api/admin/common/upload" 
                  :on-success="handleAvatarSuccess" :on-error="handleError" 
                  :headers="headers" class='upload-container'>
                    <div class="upload-container" @mouseenter="handleMouseEnter" @mouseleave="handleMouseLeave">
                      <img v-if="imageUrl" :src="imageUrl" class="avatar"/>
                      <i v-else class="el-icon-plus avatar-uploader-icon" />
                      <span v-if="showActions" class="el-upload-list__item-actions">
                        <div class="action-row">
                          <span class="el-upload-span" @click.stop="oploadImgDel">删除图片</span>
                        </div>
                        <div class="action-row">
                          <span class="el-upload-span">重新上传</span>
                        </div>
                      </span>
                    </div>
                  </el-upload>
                </el-form-item><br>

                <el-form-item label="商品描述:" prop="region">
                  <el-input v-model="ruleForm.description" type="textarea" :rows="3" maxlength="200" placeholder="商品描述，最长200字" />
                </el-form-item>
              </div>

              <div class="subBox address">
                <el-button @click="back()">取消</el-button>
                <el-button type="primary" :class="{ continue: actionType === 'add' }" @click="submitForm('ruleForm')">保存</el-button>
                <el-button v-if="actionType == 'add'" type="primary" @click="submitForm('ruleForm', 'goAnd')">保存并继续添加</el-button>
              </div>
  </el-form>

      </div>
    </div>
  </template>

  <script>
  import axios from '@/api/axios.ts';
  export default {
    data(){
      return{
        textarea: '',
        imageUrl: '',  //用于显示图片的 URL
        actionType: '',  //操作类型：修改/新增
        goodsCategoryList: [],
        showActions: false, // 控制是否显示删除和重新上传按钮
        fileList: [], // 文件列表,el-upload 组件会默认将已选择的文件存储在内部的 fileList 中
        size: 2,  //图片大小(MB)
        // headers: {token: getToken()}

      ruleForm : {
        name: '',
        id: '',
        price: '',
        code: '',
        image: '',
        description: '',
        status: true,
        categoryId: ''
        },
      }
    },

    created() {
      this.getGoodsCategoryList();
      console.log(this.$route.query.id)
      this.actionType = this.$route.query.id ? 'update' : 'add'  //判断是修改还是新增操作
      if (this.actionType === 'update') {  //如果是修改操作，先将商品信息回显
        this.getGoodsById()
      }
    },
    
    methods:{
      // 获取商品分类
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
    //查询商品
      getGoodsById(){
        if(this.actionType === 'update'){  
          //修改操作，需要根据id查询商品信息用于页面回显
          var id = this.$route.query.id
          axios.get(`/admin/goods/${id}`).then(res => {
            if(res.data.code === 1){
              this.ruleForm = res.data.data
              this.imageUrl = res.data.data.image
            }
          })
        }
      },
      back(){  //点击返回按钮后，返回商品页面
        this.$router.push('/admin/goods')  
      },
      submitForm(formName,st){  //提交表单
      (this.$refs[formName]).validate((valid) => {
        console.log(valid, 'valid')
        if (valid) {
          if (!this.ruleForm.image) return this.$message.error('商品图片不能为空')
          let params = { ...this.ruleForm }  //表单数据
          params.status =
            this.actionType === 'add' ? 0 : this.ruleForm.status ? 1 : 0  //商品状态：新增的商品默认是停售状态，修改的商品的状态为修改前的状态
          params.categoryId = this.ruleForm.categoryId
          if (this.actionType == 'add') {  //新增商品操作
            delete params.id  //删除商品主键值（由后端自动生成）
            axios.post('/admin/goods',params)
              .then(res => {
                if (res.data.code === 1) {
                  this.$message.success('商品添加成功！')
                  if (!st) {  //st没有值，表明是保存操作，修改成功就返回商品页面
                    this.$router.push('/admin/goods')
                  } else {  //st有值，表明是保存并继续添加操作，新增成功后可以继续新增商品，此时先将原有的数据清除
                    this.imageUrl = ''
                    this.ruleForm = {
                      name: '',
                      id: '',
                      price: '',
                      code: '',
                      image: '',
                      description: '',
                      status: true,
                      categoryId: ''
                    }
                    this.fileList = []
                  }
                } else {  //添加失败，返回错误信息
                  this.$message.error(res.data.desc || res.data.msg)
                }
              })
              .catch(err => {  //axios请求出现异常
                this.$message.error('请求出错了：' + err.message)
              })
          } else {  //修改商品操作
            delete params.createTime
            delete params.updateTime  //修改时间要更新，由后端自动生成
            axios.put('/admin/goods/',params)
              .then(res => {
                if (res && res.data && res.data.code === 1) {
                  this.$router.push('/admin/goods')
                  this.$message.success('商品修改成功！')
                } else {
                  this.$message.error(res.data.desc || res.data.msg)
                }
              })
              .catch(err => {
                this.$message.error('请求出错了：' + err.message)
              })
          }
        } else {
          return false
        }
      })
    },
      handleError(err, file, fileList) {  //图片上传失败
        console.log(err, file, fileList, 'handleError')
        this.$message({
          message: '图片上传失败',
        })
      },

      handleAvatarSuccess(response, file, fileList) {
        this.imageUrl = response.data
        this.ruleForm.image = response.data
        // 仅保留最新上传的文件
        this.fileList = [{ name: file.name, url: this.imageUrl }];
      },
      imageChange(value) {
        this.ruleForm.image = value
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
        this.imageUrl = ''
        this.ruleForm.image = ''
        this.fileList = []
      },
      beforeAvatarUpload(file) {
        const isLt2M = (file.size / 1024 / 1024) < this.size
        if (!isLt2M) {
          this.$message({
            message: `上传文件大小不能超过${this.size}M!`,
          })
          return false
        }
      }
    },
    computed:{  //定义根据组件的data属性计算得到的属性,这些属性的值会根据其依赖的data属性的变化而自动更新
      rules(){
        return {
          name: [
            {
              required: true,
              validator: (rule, value, callback) => {
                if (!value) {
                  callback(new Error('请输入商品名称'))
                } else {
                  const reg = /^([A-Za-z0-9\u4e00-\u9fa5]){2,20}$/
                  if (!reg.test(value)) {
                    callback(new Error('商品名称输入不符，请输入2-20个字符'))
                  } else {
                    callback()
                  }
                }
              },
              trigger: 'blur'
            }
          ],
          categoryId: [
            { required: true, message: '请选择商品分类', trigger: 'change' }
          ],
          image: {
            required: true,
            message: '商品图片不能为空'
          },
          price: [
            {
              required: true,
              // 'message': '请填写商品价格',
              validator: (rules, value, callback) => {
                const reg = /^([1-9]\d{0,5}|0)(\.\d{1,2})?$/
                if (!reg.test(value) || Number(value) <= 0) {
                  callback(
                    new Error(
                      '商品价格格式有误，请输入大于零且最多保留两位小数的金额'
                    )
                  )
                } else {
                  callback()
                }
              },
              trigger: 'blur'
            }
          ],
          code: [{ required: true, message: '请填写商品码', trigger: 'blur' }]
        }
      }
    }
  }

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

  .action-row {
    margin-top: 5px; /* 调整行之间的间距 */
    display: flex
  }

  .form-item {
    display: flex;
    align-items: center; /* 垂直方向上居中对齐 */
  }
  
  .avatar 
  {
    max-width: 150%; 
    max-height: 150px;
  }

  </style>
