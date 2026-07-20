<script>
import { useTableStore } from './store/table'

export default {
  onLaunch(options) {
    // 扫码进入:小程序码 scene 参数或页面 query 都可能含桌号
    const tableStore = useTableStore()
    tableStore.resolveFromLaunch(options)
  }
}
</script>

<style>
/* 全局样式 —— 小程序端能用 CSS 变量,不能用 backdrop-filter */
page {
  --brand: #ff5b2e;
  --brand-2: #ff7a4d;
  --brand-soft: #fff2ec;
  --text-1: #1f1f1f;
  --text-2: #595959;
  --text-3: #8c8c8c;
  --border: #f0f0f0;
  --bg: #f6f7f9;

  background: var(--bg);
  color: var(--text-1);
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Microsoft YaHei', sans-serif;
  font-size: 14px;
  line-height: 1.5;
}
</style>
