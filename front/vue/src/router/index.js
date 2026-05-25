import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import Index from '../views/Index.vue'
import Article from '../views/Article.vue'
import Personal from '../views/Personal.vue'
import Manage from '../views/Manage.vue'
import Notify from '../views/Notify.vue'
import AddArticle from '../views/AddArticle.vue'
import UpdateArticle from '../views/UpdateArticle.vue'
import ArticleList from '../views/ArticleList.vue'
import FansList from '../views/FansList.vue'
import FollowList from '../views/FollowList.vue'
import AddUser from '../views/AddUser.vue'
import UpdateUser from '../views/UpdateUser.vue'

const routes = [
  { path: '/', name: 'Index', component: Index },
  { path: '/login', name: 'Login', component: Login },
  { path: '/register', name: 'Register', component: Register },
  { path: '/article/:id', name: 'Article', component: Article },
  { path: '/personal', name: 'Personal', component: Personal },
  { path: '/manage', name: 'Manage', component: Manage },
  { path: '/notify', name: 'Notify', component: Notify },
  { path: '/add-article', name: 'AddArticle', component: AddArticle },
  { path: '/update-article/:id', name: 'UpdateArticle', component: UpdateArticle },
  { path: '/article-list', name: 'ArticleList', component: ArticleList },
  { path: '/fans-list', name: 'FansList', component: FansList },
  { path: '/follow-list', name: 'FollowList', component: FollowList },
  { path: '/add-user', name: 'AddUser', component: AddUser },
  { path: '/update-user/:id', name: 'UpdateUser', component: UpdateUser },
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
