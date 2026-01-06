<template>
  <div class="mcontaner">
    <Header></Header>

    <div class="block">
      <el-timeline>

        <el-timeline-item :timestamp="blog.created" placement="top" v-for="blog in blogs">
          <el-card>
            <div class="card-header">
              <h4>
                <router-link :to="{ name: 'BlogDetail', params: { blogId: blog.id } }">
                  {{ blog.title }}
                </router-link>
              </h4>
              <el-button v-if="hasLogin" type="text"
                :icon="isCollected(blog.id) ? 'el-icon-star-on' : 'el-icon-star-off'" @click="toggleCollect(blog.id)"
                :style="{ color: isCollected(blog.id) ? '#f56c6c' : '#909399' }">
              </el-button>
            </div>
            <p>{{ blog.description }}</p>
          </el-card>
        </el-timeline-item>

      </el-timeline>

      <el-pagination class="mpage" background layout="prev, pager, next" :current-page="currentPage"
        :page-size="pageSize" :total="total" @current-change=page>
      </el-pagination>

    </div>

  </div>
</template>

<script>
import Header from "../components/Header";

export default {
  name: "Blogs.vue",
  components: { Header },
  data() {
    return {
      blogs: {},
      currentPage: 1,
      total: 0,
      pageSize: 5,
      hasLogin: false,
      collectedBlogs: new Set(),
      topBlog: null
    }
  },
  methods: {
    page(currentPage) {
      const _this = this
      _this.$axios.get("/blogs?currentPage=" + currentPage).then(res => {
        _this.blogs = res.data.data.records
        _this.currentPage = res.data.data.current
        _this.total = res.data.data.total
        _this.pageSize = res.data.data.size
        // 如果有置顶博客，添加到博客列表顶部
        if (_this.topBlog) {
          _this.blogs.unshift(_this.topBlog)
        }
      })
    },
    isCollected(blogId) {
      return this.collectedBlogs.has(blogId)
    },
    toggleCollect(blogId) {
      const _this = this
      _this.$axios.post(`/collect/${blogId}`, {}, {
        headers: {
          "Authorization": localStorage.getItem("token")
        }
      }).then(res => {
        _this.$message.success(res.data.msg)
        // 更新收藏状态
        if (_this.collectedBlogs.has(blogId)) {
          _this.collectedBlogs.delete(blogId)
        } else {
          _this.collectedBlogs.add(blogId)
        }
      })
    },
    checkLogin() {
      this.hasLogin = !!localStorage.getItem("token")
    },
    loadCollectedBlogs() {
      const _this = this
      _this.$axios.get("/collects", {
        headers: {
          "Authorization": localStorage.getItem("token")
        }
      }).then(res => {
        const blogs = res.data.data.records
        blogs.forEach(blog => {
          _this.collectedBlogs.add(blog.id)
        })
      })
    },
    loadTopBlog() {
      const _this = this
      _this.$axios.get("/collect/top", {
        headers: {
          "Authorization": localStorage.getItem("token")
        }
      }).then(res => {
        if (res.data.data) {
          _this.topBlog = res.data.data
        }
      })
    }
  },
  created() {
    this.checkLogin()
    if (this.hasLogin) {
      this.loadCollectedBlogs()
      this.loadTopBlog()
    }
    this.page(1)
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
</style>