<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>爪印宠物领养管理系统 · SSM 整合版（赵岚 202401150336）</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body>
<div class="app-shell">
    <!-- 左侧深色侧边栏 -->
    <aside class="sidebar">
        <div class="brand">
            <div class="brand-icon">🐾</div>
            <div>
                <div class="brand-title">爪印领养救助站</div>
                <div class="brand-sub">SSM 整合宠物管理系统</div>
            </div>
        </div>

        <nav class="nav-menu" id="navMenu">
            <button class="nav-item active" data-tab="overview">
                <span class="nav-dot"></span><span>总览看板</span>
            </button>
            <div class="nav-group-label">基础数据表 CRUD（5 张表）</div>
            <button class="nav-item" data-tab="pets">
                <span class="nav-dot"></span><span>宠物档案管理</span>
            </button>
            <button class="nav-item" data-tab="categories">
                <span class="nav-dot"></span><span>宠物品类管理</span>
            </button>
            <button class="nav-item" data-tab="adopters">
                <span class="nav-dot"></span><span>领养人管理</span>
            </button>
            <button class="nav-item" data-tab="records">
                <span class="nav-dot"></span><span>领养记录管理</span>
            </button>
            <button class="nav-item" data-tab="health">
                <span class="nav-dot"></span><span>宠物健康档案</span>
            </button>
            <div class="nav-group-label">MyBatis 多表关联专题</div>
            <button class="nav-item nav-highlight" data-tab="relations">
                <span class="nav-dot"></span><span>多表关联查询中心</span>
            </button>
        </nav>

        <div class="student-card">
            <div class="student-badge">2024级软件工程3班</div>
            <div class="student-row"><strong>姓名：</strong>赵岚</div>
            <div class="student-row"><strong>学号：</strong>202401150336</div>
            <div class="student-pkg">com.zhaolan202401150336</div>
        </div>
    </aside>

    <!-- 右侧主内容区 -->
    <main class="main-area">
        <header class="topbar">
            <div>
                <h1 id="pageTitle">总览看板</h1>
                <p id="pageDesc">Spring 5 + Spring MVC + MyBatis 3 + Druid 数据源整合演示</p>
            </div>
            <div class="topbar-right">
                <span class="env-pill">MySQL · pet_adoption</span>
                <button class="btn btn-ghost" id="btnRefreshAll">刷新当前数据</button>
            </div>
        </header>

        <!-- 1. 总览看板 -->
        <section class="tab-panel active" id="tab-overview">
            <div class="stats-grid" id="statsGrid">
                <div class="stat-card accent-orange">
                    <div class="stat-label">在册宠物总数</div>
                    <div class="stat-value" id="statPetCount">-</div>
                    <div class="stat-meta">待领养 <span id="statAvailable">-</span> · 已领养 <span id="statAdopted">-</span></div>
                </div>
                <div class="stat-card accent-teal">
                    <div class="stat-label">宠物品类数</div>
                    <div class="stat-value" id="statCategoryCount">-</div>
                    <div class="stat-meta">pet_category 一对多主表</div>
                </div>
                <div class="stat-card accent-amber">
                    <div class="stat-label">注册领养人</div>
                    <div class="stat-value" id="statAdopterCount">-</div>
                    <div class="stat-meta">adopter 多对多关联主表</div>
                </div>
                <div class="stat-card accent-slate">
                    <div class="stat-label">领养记录 / 健康档案</div>
                    <div class="stat-value"><span id="statRecordCount">-</span> / <span id="statHealthCount">-</span></div>
                    <div class="stat-meta">中间表与一对一健康档案</div>
                </div>
            </div>

            <div class="overview-cards">
                <div class="panel-card">
                    <div class="panel-header">
                        <h3>SSM 核心技术整合清单</h3>
                        <span class="tag tag-orange">架构规范</span>
                    </div>
                    <ul class="arch-list">
                        <li><strong>Spring 容器：</strong><code>applicationContext.xml</code> 加载 <code>db.properties</code>，装配 <strong>Druid</strong> 数据源与声明式事务 <code>@Transactional</code></li>
                        <li><strong>MyBatis 整合：</strong><code>SqlSessionFactoryBean</code> + <code>MapperScannerConfigurer</code> + <code>mybatis-config.xml</code>（开启驼峰命名与类型别名）</li>
                        <li><strong>Spring MVC：</strong><code>DispatcherServlet</code> + <code>InternalResourceViewResolver</code> + <code>DateConverter</code> + <code>RequestLogInterceptor</code> 拦截器</li>
                        <li><strong>事务联动：</strong>新增领养记录自动同步宠物状态为「已领养」，删除记录且无其它关联时自动恢复「待领养」</li>
                    </ul>
                </div>

                <div class="panel-card">
                    <div class="panel-header">
                        <h3>三种多表关联查询快速入口</h3>
                        <span class="tag tag-teal">MyBatis ResultMap</span>
                    </div>
                    <div class="quick-links">
                        <button class="quick-btn" onclick="openRelationSubtab('one-to-many')">
                            <div class="quick-title">一对多查询（1 : N）</div>
                            <div class="quick-sub">pet_category → pet（&lt;collection&gt; 映射品类下全部宠物）</div>
                        </button>
                        <button class="quick-btn" onclick="openRelationSubtab('one-to-one')">
                            <div class="quick-title">一对一查询（1 : 1）</div>
                            <div class="quick-sub">pet → pet_health（&lt;association&gt; 映射宠物专属健康档案）</div>
                        </button>
                        <button class="quick-btn" onclick="openRelationSubtab('many-to-many')">
                            <div class="quick-title">多对多查询（M : N）</div>
                            <div class="quick-sub">adopter ↔ pet（经 adoption_record 三表联查领养宠物集）</div>
                        </button>
                    </div>
                </div>
            </div>
        </section>

        <!-- 2. 宠物档案管理 -->
        <section class="tab-panel" id="tab-pets">
            <div class="toolbar">
                <div class="filter-group">
                    <input type="text" id="petSearchName" class="input" placeholder="搜索宠物名字或品种...">
                    <select id="petSearchCategory" class="input">
                        <option value="">全部品类</option>
                    </select>
                    <select id="petSearchStatus" class="input">
                        <option value="">全部状态</option>
                        <option value="待领养">待领养</option>
                        <option value="已领养">已领养</option>
                    </select>
                    <button class="btn btn-secondary" id="btnSearchPets">查询</button>
                    <button class="btn btn-ghost" id="btnResetPets">重置</button>
                </div>
                <button class="btn btn-primary" onclick="openPetModal()">+ 新增宠物</button>
            </div>
            <div class="table-card">
                <table class="data-table">
                    <thead>
                    <tr>
                        <th>编号</th>
                        <th>名字</th>
                        <th>所属品类</th>
                        <th>品种</th>
                        <th>年龄</th>
                        <th>性别</th>
                        <th>领养状态</th>
                        <th>入园日期</th>
                        <th>操作</th>
                    </tr>
                    </thead>
                    <tbody id="petsTableBody"></tbody>
                </table>
            </div>
        </section>

        <!-- 3. 宠物品类管理 -->
        <section class="tab-panel" id="tab-categories">
            <div class="toolbar">
                <div class="toolbar-hint">管理 <code>pet_category</code> 表数据，支持增删改查及品类下宠物统计。</div>
                <button class="btn btn-primary" onclick="openCategoryModal()">+ 新增品类</button>
            </div>
            <div class="table-card">
                <table class="data-table">
                    <thead>
                    <tr>
                        <th>编号</th>
                        <th>品类名称</th>
                        <th>品类描述</th>
                        <th>下属宠物数</th>
                        <th>操作</th>
                    </tr>
                    </thead>
                    <tbody id="categoriesTableBody"></tbody>
                </table>
            </div>
        </section>

        <!-- 4. 领养人管理 -->
        <section class="tab-panel" id="tab-adopters">
            <div class="toolbar">
                <div class="filter-group">
                    <input type="text" id="adopterKeyword" class="input" placeholder="按姓名、电话或地址检索...">
                    <button class="btn btn-secondary" id="btnSearchAdopters">查询</button>
                    <button class="btn btn-ghost" id="btnResetAdopters">重置</button>
                </div>
                <button class="btn btn-primary" onclick="openAdopterModal()">+ 新增领养人</button>
            </div>
            <div class="table-card">
                <table class="data-table">
                    <thead>
                    <tr>
                        <th>编号</th>
                        <th>姓名</th>
                        <th>性别</th>
                        <th>联系电话</th>
                        <th>家庭住址</th>
                        <th>身份证号</th>
                        <th>操作</th>
                    </tr>
                    </thead>
                    <tbody id="adoptersTableBody"></tbody>
                </table>
            </div>
        </section>

        <!-- 5. 领养记录管理 -->
        <section class="tab-panel" id="tab-records">
            <div class="toolbar">
                <div class="toolbar-hint">中间表 <code>adoption_record</code>：新增领养自动通过 Spring 声明式事务将宠物更新为「已领养」。</div>
                <button class="btn btn-primary" onclick="openRecordModal()">+ 登记领养记录</button>
            </div>
            <div class="table-card">
                <table class="data-table">
                    <thead>
                    <tr>
                        <th>记录号</th>
                        <th>领养宠物</th>
                        <th>领养人</th>
                        <th>联系电话</th>
                        <th>领养日期</th>
                        <th>经办人</th>
                        <th>备注</th>
                        <th>操作</th>
                    </tr>
                    </thead>
                    <tbody id="recordsTableBody"></tbody>
                </table>
            </div>
        </section>

        <!-- 6. 宠物健康档案管理 -->
        <section class="tab-panel" id="tab-health">
            <div class="toolbar">
                <div class="toolbar-hint">健康档案表 <code>pet_health</code>：<code>pet_id</code> 既是主键又是外键，与宠物表严格一对一。</div>
                <button class="btn btn-primary" onclick="openHealthModal()">+ 新建健康档案</button>
            </div>
            <div class="table-card">
                <table class="data-table">
                    <thead>
                    <tr>
                        <th>宠物编号</th>
                        <th>宠物名字 / 品种</th>
                        <th>疫苗状态</th>
                        <th>绝育状态</th>
                        <th>体检日期</th>
                        <th>健康备注</th>
                        <th>操作</th>
                    </tr>
                    </thead>
                    <tbody id="healthTableBody"></tbody>
                </table>
            </div>
        </section>

        <!-- 7. 多表关联查询中心 -->
        <section class="tab-panel" id="tab-relations">
            <div class="subtab-bar">
                <button class="subtab-btn active" data-subtab="one-to-many">一对多：品类 → 宠物列表</button>
                <button class="subtab-btn" data-subtab="one-to-one">一对一：宠物 → 健康档案</button>
                <button class="subtab-btn" data-subtab="many-to-many">多对多：领养人 ↔ 宠物集合</button>
            </div>

            <!-- 一对多 -->
            <div class="subtab-content active" id="rel-one-to-many">
                <div class="rel-banner">
                    <div>
                        <strong>MyBatis 一对多关联（&lt;collection property="pets" ofType="Pet"&gt;）</strong>
                        <p>SQL：<code>pet_category LEFT JOIN pet ON c.id = p.category_id</code>，调用 <code>PetCategoryMapper.selectCategoryWithPets / selectAllWithPets</code></p>
                    </div>
                    <div class="filter-group">
                        <select id="relCategoryFilter" class="input">
                            <option value="">查询全部品类</option>
                        </select>
                        <button class="btn btn-primary" onclick="loadOneToMany()">执行一对多查询</button>
                    </div>
                </div>
                <div class="relation-grid" id="oneToManyContainer"></div>
            </div>

            <!-- 一对一 -->
            <div class="subtab-content" id="rel-one-to-one">
                <div class="rel-banner">
                    <div>
                        <strong>MyBatis 一对一关联（&lt;association property="health" javaType="PetHealth"&gt;）</strong>
                        <p>SQL：<code>pet LEFT JOIN pet_health ON p.id = h.pet_id</code>，调用 <code>PetMapper.selectPetWithHealth / selectAllWithHealth</code></p>
                    </div>
                    <div class="filter-group">
                        <select id="relPetFilter" class="input">
                            <option value="">查询全部宠物</option>
                        </select>
                        <button class="btn btn-primary" onclick="loadOneToOne()">执行一对一查询</button>
                    </div>
                </div>
                <div class="relation-grid" id="oneToOneContainer"></div>
            </div>

            <!-- 多对多 -->
            <div class="subtab-content" id="rel-many-to-many">
                <div class="rel-banner">
                    <div>
                        <strong>MyBatis 多对多关联（三表联查：adopter → adoption_record → pet）</strong>
                        <p>SQL：<code>adopter LEFT JOIN adoption_record LEFT JOIN pet</code>，调用 <code>AdopterMapper.selectAdopterWithPets / selectAllWithPets</code></p>
                    </div>
                    <div class="filter-group">
                        <select id="relAdopterFilter" class="input">
                            <option value="">查询全部领养人</option>
                        </select>
                        <button class="btn btn-primary" onclick="loadManyToMany()">执行多对多查询</button>
                    </div>
                </div>
                <div class="relation-grid" id="manyToManyContainer"></div>
            </div>
        </section>
    </main>
</div>

<!-- 通用模态框 -->
<div class="modal-backdrop" id="modalBackdrop">
    <div class="modal-box">
        <div class="modal-header">
            <h3 id="modalTitle">表单</h3>
            <button class="modal-close" onclick="closeModal()">&times;</button>
        </div>
        <form id="modalForm" class="modal-body"></form>
    </div>
</div>

<!-- Toast 提示 -->
<div class="toast" id="toast"></div>

<script>
    window.APP_CTX = '${pageContext.request.contextPath}';
</script>
<script src="${pageContext.request.contextPath}/static/js/axios.min.js"></script>
<script src="${pageContext.request.contextPath}/static/js/app.js"></script>
</body>
</html>
