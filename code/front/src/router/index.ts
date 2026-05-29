import { createRouter, createWebHistory } from "vue-router";
import AppShell from "../layouts/AppShell.vue";

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: "/",
      component: AppShell,
      redirect: "/workbench/products",
      children: [
        {
          path: "/workbench/products",
          name: "workbench-products",
          component: () => import("../views/WorkbenchProductsView.vue"),
          meta: {
            title: "商品工作台",
            subtitle: "查看采集商品、进入单个商品的运营工作区。"
          }
        },
        {
          path: "/workbench/products/:id",
          name: "product-workspace",
          component: () => import("../views/ProductWorkspaceView.vue"),
          meta: {
            title: "商品运营工作台",
            subtitle: "围绕单个商品查看工作台状态、SKU、属性和图片资源。"
          }
        },
        {
          path: "/admin/config",
          name: "admin-config",
          component: () => import("../views/AdminConfigView.vue"),
          meta: {
            title: "后台配置中心",
            subtitle: "统一管理枚举、字段、图片方案、提示词模板与 AI 服务配置。"
          }
        }
      ]
    }
  ]
});

export default router;
