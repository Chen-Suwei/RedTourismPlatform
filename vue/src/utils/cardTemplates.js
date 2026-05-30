export const cardTemplates = [
    {
        id: 'info-card',
        name: '信息提示卡',
        icon: 'InfoFilled',
        category: '提示',
        description: '用于重要信息提示',
        html: `
      <div class="custom-card info-card">
        <div class="card-icon">ℹ️</div>
        <div class="card-content">
          <h4 class="card-title">提示信息</h4>
          <p class="card-text">这里是提示内容，可以填写重要信息。</p>
        </div>
      </div>
    `
    },
    {
        id: 'warning-card',
        name: '警告提示卡',
        icon: 'Warning',
        category: '提示',
        description: '用于警告信息提示',
        html: `
      <div class="custom-card warning-card">
        <div class="card-icon">⚠️</div>
        <div class="card-content">
          <h4 class="card-title">警告</h4>
          <p class="card-text">这里显示警告信息，请用户注意。</p>
        </div>
      </div>
    `
    },
    {
        id: 'success-card',
        name: '成功提示卡',
        icon: 'SuccessFilled',
        category: '提示',
        description: '用于成功信息提示',
        html: `
      <div class="custom-card success-card">
        <div class="card-icon">✅</div>
        <div class="card-content">
          <h4 class="card-title">操作成功</h4>
          <p class="card-text">操作已完成，继续下一步操作。</p>
        </div>
      </div>
    `
    },
    {
        id: 'quote-card',
        name: '引用卡片',
        icon: 'Quote',
        category: '引用',
        description: '用于引用名言或他人观点',
        html: `
      <div class="custom-card quote-card">
        <div class="quote-mark">"</div>
        <div class="quote-content">
          <p class="quote-text">这里是引用内容，可以填写名言或观点。</p>
          <p class="quote-author">—— 作者</p>
        </div>
      </div>
    `
    },
    {
        id: 'code-card',
        name: '代码卡片',
        icon: 'Code',
        category: '代码',
        description: '用于展示代码片段',
        html: `
      <div class="custom-card code-card">
        <div class="code-header">
          <span>代码示例</span>
          <button class="copy-btn">复制</button>
        </div>
        <pre class="code-content"><code>function example() {
  console.log('Hello World');
  return true;
}</code></pre>
      </div>
    `
    },
    {
        id: 'image-card',
        name: '图文卡片',
        icon: 'Picture',
        category: '多媒体',
        description: '带标题和描述的图片卡片',
        html: `
      <div class="custom-card image-card">
        <div class="card-image">
          <img src="/placeholder-image.jpg" alt="卡片图片">
        </div>
        <div class="card-body">
          <h4 class="card-title">图片标题</h4>
          <p class="card-description">这里是图片的描述文字，可以填写更多信息。</p>
        </div>
      </div>
    `
    },
    {
        id: 'profile-card',
        name: '个人资料卡',
        icon: 'User',
        category: '资料',
        description: '展示个人或作者信息',
        html: `
      <div class="custom-card profile-card">
        <div class="profile-avatar">
          <img src="/default-avatar.png" alt="头像">
        </div>
        <div class="profile-info">
          <h4 class="profile-name">用户名</h4>
          <p class="profile-bio">这里是个人简介，可以填写简短介绍。</p>
          <div class="profile-stats">
            <span>文章: 10</span>
            <span>粉丝: 100</span>
          </div>
        </div>
      </div>
    `
    },
    {
        id: 'link-card',
        name: '链接卡片',
        icon: 'Link',
        category: '链接',
        description: '用于展示外部链接预览',
        html: `
      <a href="#" class="custom-card link-card" target="_blank">
        <div class="link-icon">🔗</div>
        <div class="link-info">
          <h4 class="link-title">链接标题</h4>
          <p class="link-description">链接描述信息显示在这里</p>
          <span class="link-url">example.com</span>
        </div>
      </a>
    `
    },
    {
        id: 'stats-card',
        name: '数据统计卡',
        icon: 'DataLine',
        category: '数据',
        description: '展示统计数据',
        html: `
      <div class="custom-card stats-card">
        <div class="stats-header">
          <h4>数据统计</h4>
          <span class="stats-period">本周</span>
        </div>
        <div class="stats-grid">
          <div class="stat-item">
            <span class="stat-label">访问量</span>
            <span class="stat-value">1,234</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">点赞数</span>
            <span class="stat-value">567</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">评论数</span>
            <span class="stat-value">89</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">收藏数</span>
            <span class="stat-value">234</span>
          </div>
        </div>
      </div>
    `
    },
    {
        id: 'timeline-card',
        name: '时间线卡片',
        icon: 'Timer',
        category: '时间',
        description: '展示时间线信息',
        html: `
      <div class="custom-card timeline-card">
        <div class="timeline-item">
          <div class="timeline-dot"></div>
          <div class="timeline-content">
            <span class="timeline-time">2024-01-01</span>
            <p class="timeline-text">事件描述</p>
          </div>
        </div>
        <div class="timeline-item">
          <div class="timeline-dot"></div>
          <div class="timeline-content">
            <span class="timeline-time">2024-01-02</span>
            <p class="timeline-text">第二个事件</p>
          </div>
        </div>
      </div>
    `
    }
]

// 按类别分组
export const getCardsByCategory = () => {
    const categories = {}
    cardTemplates.forEach(card => {
        if (!categories[card.category]) {
            categories[card.category] = []
        }
        categories[card.category].push(card)
    })
    return categories
}