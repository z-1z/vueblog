<template>
  <div class="mcontaner">
    <Header></Header>

    <div class="block">
      <el-timeline>

        <el-timeline-item :timestamp="blog.created" placement="top" v-for="blog in blogs">
          <el-card>
            <div style="position: relative;">
              <h4>
                <router-link :to="{ name: 'BlogDetail', params: { blogId: blog.id } }">
                  {{ blog.title }}
                </router-link>
                <el-tag v-if="blog.isTop" type="warning" size="mini" style="margin-left: 10px;">置顶</el-tag>
              </h4>
              <p>{{ blog.description }}</p>
              <el-button v-if="hasLogin" :type="blog.favorite ? 'warning' : 'info'" icon="el-icon-star" circle
                size="mini" style="position: absolute; top: 10px; right: 10px;" @click="toggleFavorite(blog)">
              </el-button>
            </div>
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
      hasLogin: false
    }
  },
  methods: {
    page(currentPage) {
      const _this = this
      _this.$axios.get("/blogs?currentPage=" + currentPage).then(res => {
        console.log(res)
        _this.blogs = res.data.data.records
        _this.currentPage = res.data.data.current
        _this.total = res.data.data.total
        _this.pageSize = res.data.data.size

        // 检查每个博客的收藏状态
        if (_this.hasLogin) {
          _this.checkFavorites()
        }
      })
    },
    checkFavorites() {
      // 新的API已经返回了收藏信息，不需要额外检查
    },
    toggleFavorite(blog) {
      const _this = this
      if (!blog.favorite) {
        _this.$axios.post("/favorite/" + blog.id).then(() => {
          blog.favorite = true
          _this.$message.success('收藏成功')
        })
      } else {
        _this.$axios.delete("/favorite/" + blog.id).then(() => {
          blog.favorite = false
          _this.$message.success('取消收藏成功')
        })
      }
    }
  },
  created() {
    this.hasLogin = !!this.$store.getters.getUser.username
    this.page(1)
  }
}
</script>

<style scoped>
.mpage {
  margin: 0 auto;
  text-align: center;
}
</style>