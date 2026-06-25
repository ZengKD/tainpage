<template>
  <footer class="footer">
    <div class="footer-content">
      <div class="footer-links">
        <a href="#" class="footer-link">服务协议</a>
        <a href="#" class="footer-link">隐私政策</a>
        <a href="#" class="footer-link">帮助中心</a>
      </div>
      <p class="footer-copyright">© 2024 校园跑腿系统 版权所有</p>
    </div>
  </footer>
</template>

<script setup>
</script>

<style scoped>
.footer {
  background: #f8f9fa;
  padding: 20px 0;
  border-top: 1px solid #e9ecef;
  margin-top: 40px;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  text-align: center;
}

.footer-links {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-bottom: 12px;
}

.footer-link {
  color: #6c757d;
  text-decoration: none;
  font-size: 14px;
}

.footer-link:hover {
  color: #667eea;
}

.footer-copyright {
  color: #adb5bd;
  font-size: 12px;
}
</style>