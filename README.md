 班级投票评比系统（Class Voting & Evaluation System）

基于 Spring Boot + Vue.js 的前后端分离班级投票评比平台。

 ✨ 主要功能

- **投票全流程管理**：活动创建、单选/多选/匿名配置、时间窗口控制、学生账号批量导入
- <img width="841" height="399" alt="image" src="https://github.com/user-attachments/assets/523c1fed-a14e-4889-ba02-14922f317b8b" />

- **实时可视化大屏**：ECharts + WebSocket 秒级推送，柱状图/玫瑰饼图/参与率仪表盘
- <img width="800" height="422" alt="image" src="https://github.com/user-attachments/assets/c3b0e192-d305-4c04-9775-b0ade4490bc9" />

- **智能分析**：Holt-Winters 时间序列趋势预测、孤立森林异常投票检测（自动标红预警）
- <img width="852" height="386" alt="image" src="https://github.com/user-attachments/assets/757c994b-62e4-4930-8764-982e04ddea9f" />

- **AI 智能点评**：基于大语言模型生成结构化分析报告（需自行配置 API Key）
- <img width="865" height="205" alt="image" src="https://github.com/user-attachments/assets/c406ddf8-e714-4804-b43c-75905094a38a" />

- **词云可视化**：HanLP 分词 + TF-IDF 提取高频词，ECharts-WordCloud 实时渲染
- <img width="840" height="442" alt="image" src="https://github.com/user-attachments/assets/02095447-f102-4b44-b417-1cc32bd64a33" />

- **数据导出**：Excel 投票记录导出、PDF 分析报告生成
- <img width="862" height="445" alt="image" src="https://github.com/user-attachments/assets/df8b28d6-b214-4bbe-a39e-d687aa986908" />

- **历史归档**：投票结束自动归档，公示门户按学期/活动类型多维检索
- <img width="789" height="395" alt="image" src="https://github.com/user-attachments/assets/003de9e5-ecac-4455-b678-ee7ed0264170" />


&gt; ⚠️ AI 智能点评需申请阿里云百炼（通义千问）API Key，配置环境变量 `QWEN_API_KEY`
&gt; 或配置文件中的 `qwen.api-key` 后启用，未配置时该功能会提示但其他功能不受影响。

 🛠 技术栈

| 端 | 技术 |
|---|---|
| 后端 | Spring Boot、Spring Security + JWT、MyBatis Plus、WebSocket (STOMP)、MySQL、Redis |
| 前端 | Vue.js、Vue Router、Vuex、Axios、ECharts、ECharts-WordCloud |
| 智能分析 | Holt-Winters 指数平滑、Isolation Forest、HanLP、TF-IDF、Qwen LLM |

 🚀 本地运行

 1. 初始化数据库
- 创建 MySQL 数据库（utf8mb4），导入 `sql/` 目录下的建表脚本
- 将 `backend/src/main/resources/application-example.yml` 复制为 `application.yml`，
  填入你的数据库账号密码

 2. 启动后端
- 用 IDEA 打开 backend 目录，等待 Maven 依赖下载完成
- 运行主类 `com.classvote.ClassVoteApplication`

 3. 启动前端
```bash
# 进入前端目录
npm install
npm run serve
```
浏览器访问终端输出的地址（默认 http://localhost:8081）

 📊 性能

JMeter 压测：200 并发用户 / 2000 次请求，成功率 100%，平均响应时间 156ms。

 📄 License

MIT License
