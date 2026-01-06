<template>
    <div class="mcontaner">
        <Header></Header>

        <div class="block">
            <h2>我的收藏</h2>
            <el-divider></el-divider>

            <div v-if="favorites.length === 0" style="text-align: center; padding: 50px;">
                <p>暂无收藏的博客</p>
            </div>

            <el-timeline v-else>
                <el-timeline-item :timestamp="favorite.created" placement="top" v-for="favorite in favorites">
                    <el-card>
                        <div style="position: relative;">
                            <h4>
                                <router-link :to="{ name: 'BlogDetail', params: { blogId: favorite.blogId } }">
                                    {{ favorite.title }}
                                </router-link>
                                <el-tag v-if="favorite.isTop" type="warning" size="mini"
                                    style="margin-left: 10px;">置顶</el-tag>
                            </h4>
                            <p>{{ favorite.description }}</p>
                            <div style="position: absolute; top: 10px; right: 10px;">
                                <el-button v-if="!favorite.isTop" type="primary" icon="el-icon-top" circle size="mini"
                                    @click="setTop(favorite)" title="设为置顶">
                                </el-button>
                                <el-button v-if="favorite.isTop" type="warning" icon="el-icon-bottom" circle size="mini"
                                    @click="cancelTop(favorite)" title="取消置顶">
                                </el-button>
                                <el-button type="danger" icon="el-icon-delete" circle size="mini"
                                    @click="removeFavorite(favorite)" title="取消收藏">
                                </el-button>
                            </div>
                        </div>
                    </el-card>
                </el-timeline-item>
            </el-timeline>
        </div>

    </div>
</template>

<script>
import Header from "../components/Header";

export default {
    name: "Favorites.vue",
    components: { Header },
    data() {
        return {
            favorites: []
        }
    },
    methods: {
        loadFavorites() {
            const _this = this
            _this.$axios.get("/favorites").then(res => {
                _this.favorites = res.data.data
            })
        },
        setTop(favorite) {
            const _this = this
            _this.$axios.post("/favorite/top/" + favorite.blogId).then(() => {
                _this.$message.success('置顶成功')
                _this.loadFavorites()
            })
        },
        cancelTop(favorite) {
            const _this = this
            _this.$axios.delete("/favorite/top/" + favorite.blogId).then(() => {
                _this.$message.success('取消置顶成功')
                _this.loadFavorites()
            })
        },
        removeFavorite(favorite) {
            const _this = this
            this.$confirm('确定要取消收藏这篇博客吗？', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                _this.$axios.delete("/favorite/" + favorite.blogId).then(() => {
                    _this.$message.success('取消收藏成功')
                    _this.loadFavorites()
                })
            })
        }
    },
    created() {
        this.loadFavorites()
    }
}
</script>

<style scoped></style>