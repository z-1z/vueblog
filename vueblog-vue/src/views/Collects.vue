<template>
  <div class="mcontaner">
    <Header></Header>

    <div class="block">
      <h3>我的收藏</h3>
      <el-timeline>

        <el-timeline-item :timestamp="blog.created" placement="top" v-for="blog in blogs">
          <el-card>
            <div class="card-header">
              <h4>
                <router-link :to="{name: 'BlogDetail', params: {blogId: blog.id}}">
                  {{blog.title}}
                </router-link>
                <span v-if="isTop(blog.id)" class="top-tag">置顶</span>
              </h4>
              <el-button 
                type="primary" 
                size="small" 
                :icon="isTop(blog.id) ? 'el-icon-star-on' : 'el-icon-star-off'" 
                @click="setTop(blog.id)"
              >
                {{isTop(blog.id) ? '已置顶' : '置顶'}}
              </el-button>
            </div>
            <p>{{blog.description}}</p>
          </el-card>
        </el-timeline-item>

      </el-timeline>

      <el-pagination class="mpage"
                     background
                     layout="prev, pager, next"
                     :current-page="currentPage"
                     :page-size="pageSize"
                     :total="total"
                     @current-change=page>
      </el-pagination>

    </div>

  </div>
</template>

<script>
  import Header from "../components/Header";

  export default {
    name: "Collects.vue",
    components: {Header},
    data() {
      return {
        blogs: {},
        currentPage: 1,
        total: 0,
        pageSize: 5,
        topBlogId: null
      }
    },
    methods: {
      page(currentPage) {
        const _this = this
        _this.currentPage = currentPage
        _this.loadData()
      },
      loadData() {
        const _this = this
        _this.$axios.get("/collects?currentPage=" + _this.currentPage, {
          headers: {
            "Authorization": localStorage.getItem("token")
          }
        }).then(res => {
          _this.blogs = res.data.data.records
          _this.total = res.data.data.total
          _this.pageSize = res.data.data.size
        })
      },
      setTop(blogId) {
        const _this = this
        _this.$axios.post(`/collect/top/${blogId}`, {}, {
          headers: {
            "Authorization": localStorage.getItem("token")
          }
        }).then(res => {
          _this.$message.success(res.data.msg)
          _this.loadData()
        })
      },
      isTop(blogId) {
        return this.topBlogId === blogId
      }
    },
    created() {
      this.loadData()
      // 获取置顶博客
      const _this = this
      _this.$axios.get("/collect/top", {
        headers: {
          "Authorization": localStorage.getItem("token")
        }
      }).then(res => {
        if (res.data.data) {
          _this.topBlogId = res.data.data.id
        }
      })
    }
  }
</script>

<style scoped>
  .mpage {
    margin: 0 auto;
    text-align: center;
  }
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 10px;
  }
  .top-tag {
    background-color: #f56c6c;
    color: white;
    font-size: 12px;
    padding: 2px 6px;
    border-radius: 4px;
    margin-left: 10px;
  }
</style>
