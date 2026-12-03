const api = axios.create({
    baseURL: (window.APP_CTX || '') + '/api',
    timeout: 10000
});

const state = {
    currentTab: 'overview',
    categories: [],
    pets: [],
    adopters: [],
    records: [],
    healthList: []
};

const TAB_META = {
    overview: ['总览看板', 'Spring 5 + Spring MVC + MyBatis 3 + Druid 数据源整合演示'],
    pets: ['宠物档案管理', 'pet 表完整 CRUD 与动态 SQL 多条件检索'],
    categories: ['宠物品类管理', 'pet_category 表增删改查与一对多主表管理'],
    adopters: ['领养人管理', 'adopter 表增删改查与模糊搜索'],
    records: ['领养记录管理', 'adoption_record 中间表管理（Spring 声明式事务同步宠物状态）'],
    health: ['宠物健康档案', 'pet_health 一对一健康档案增删改查'],
    relations: ['多表关联查询中心', 'MyBatis 一对多 / 一对一 / 多对多关联映射实时可视化演示']
};

function esc(val) {
    if (val === null || val === undefined) return '';
    return String(val)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;');
}

function showToast(msg, isError = false) {
    const el = document.getElementById('toast');
    el.textContent = msg;
    el.className = 'toast show' + (isError ? ' error' : '');
    clearTimeout(window._toastTimer);
    window._toastTimer = setTimeout(() => {
        el.className = 'toast';
    }, 2800);
}

async function callApi(promise) {
    try {
        const res = await promise;
        const body = res.data;
        if (body.code !== 200) {
            showToast(body.message || '操作失败', true);
            return null;
        }
        return body;
    } catch (e) {
        showToast('请求失败：' + (e.response?.data?.message || e.message), true);
        return null;
    }
}

function switchTab(tab) {
    state.currentTab = tab;
    document.querySelectorAll('.nav-item').forEach(btn => {
        btn.classList.toggle('active', btn.dataset.tab === tab);
    });
    document.querySelectorAll('.tab-panel').forEach(sec => {
        sec.classList.toggle('active', sec.id === 'tab-' + tab);
    });
    const meta = TAB_META[tab] || ['宠物领养管理系统', ''];
    document.getElementById('pageTitle').textContent = meta[0];
    document.getElementById('pageDesc').textContent = meta[1];
    refreshCurrentTab();
}

function openRelationSubtab(subtab) {
    switchTab('relations');
    document.querySelectorAll('.subtab-btn').forEach(b => {
        b.classList.toggle('active', b.dataset.subtab === subtab);
    });
    document.querySelectorAll('.subtab-content').forEach(c => {
        c.classList.toggle('active', c.id === 'rel-' + subtab);
    });
    if (subtab === 'one-to-many') loadOneToMany();
    if (subtab === 'one-to-one') loadOneToOne();
    if (subtab === 'many-to-many') loadManyToMany();
}

async function loadBaseOptions() {
    const [catRes, petRes, adpRes] = await Promise.all([
        callApi(api.get('/categories')),
        callApi(api.get('/pets')),
        callApi(api.get('/adopters'))
    ]);
    if (catRes) state.categories = catRes.data || [];
    if (petRes) state.pets = petRes.data || [];
    if (adpRes) state.adopters = adpRes.data || [];

    const catSel = document.getElementById('petSearchCategory');
    const prevCat = catSel.value;
    catSel.innerHTML = '<option value="">全部品类</option>' +
        state.categories.map(c => `<option value="${c.id}">${esc(c.name)}</option>`).join('');
    catSel.value = prevCat;

    const relCatSel = document.getElementById('relCategoryFilter');
    relCatSel.innerHTML = '<option value="">查询全部品类</option>' +
        state.categories.map(c => `<option value="${c.id}">${c.id} - ${esc(c.name)}</option>`).join('');

    const relPetSel = document.getElementById('relPetFilter');
    relPetSel.innerHTML = '<option value="">查询全部宠物</option>' +
        state.pets.map(p => `<option value="${p.id}">${p.id} - ${esc(p.name)} (${esc(p.breed)})</option>`).join('');

    const relAdpSel = document.getElementById('relAdopterFilter');
    relAdpSel.innerHTML = '<option value="">查询全部领养人</option>' +
        state.adopters.map(a => `<option value="${a.id}">${a.id} - ${esc(a.name)}</option>`).join('');
}

async function refreshCurrentTab() {
    await loadBaseOptions();
    switch (state.currentTab) {
        case 'overview': await loadStats(); break;
        case 'pets': await loadPets(); break;
        case 'categories': await loadCategories(); break;
        case 'adopters': await loadAdopters(); break;
        case 'records': await loadRecords(); break;
        case 'health': await loadHealthList(); break;
        case 'relations':
            await loadOneToMany();
            await loadOneToOne();
            await loadManyToMany();
            break;
    }
}

async function loadStats() {
    const res = await callApi(api.get('/dashboard/stats'));
    if (!res) return;
    const d = res.data;
    document.getElementById('statPetCount').textContent = d.petCount;
    document.getElementById('statAvailable').textContent = d.availablePetCount;
    document.getElementById('statAdopted').textContent = d.adoptedPetCount;
    document.getElementById('statCategoryCount').textContent = d.categoryCount;
    document.getElementById('statAdopterCount').textContent = d.adopterCount;
    document.getElementById('statRecordCount').textContent = d.recordCount;
    document.getElementById('statHealthCount').textContent = d.healthCount;
}

/* ==================== 1. 宠物管理 ==================== */
async function loadPets() {
    const params = {};
    const name = document.getElementById('petSearchName').value.trim();
    const categoryId = document.getElementById('petSearchCategory').value;
    const status = document.getElementById('petSearchStatus').value;
    if (name) params.name = name;
    if (categoryId) params.categoryId = categoryId;
    if (status) params.status = status;

    const res = await callApi(api.get('/pets', { params }));
    if (!res) return;
    const list = res.data || [];
    const tbody = document.getElementById('petsTableBody');
    if (!list.length) {
        tbody.innerHTML = '<tr><td colspan="9" class="empty-cell">暂无符合条件的宠物记录</td></tr>';
        return;
    }
    tbody.innerHTML = list.map(p => `
        <tr>
            <td>#${p.id}</td>
            <td><strong>${esc(p.name)}</strong></td>
            <td><span class="tag tag-orange">${esc(p.categoryName || ('品类#' + p.categoryId))}</span></td>
            <td>${esc(p.breed)}</td>
            <td>${p.age ?? '-'} 岁</td>
            <td>${esc(p.gender)}</td>
            <td><span class="tag ${p.status === '已领养' ? 'tag-teal' : 'tag-warn'}">${esc(p.status)}</span></td>
            <td>${esc(p.intakeDate || '-')}</td>
            <td class="ops-cell">
                <button class="btn btn-sm btn-info" onclick="viewPetHealthQuick(${p.id})">健康卡</button>
                <button class="btn btn-sm btn-edit" onclick="openPetModal(${p.id})">编辑</button>
                <button class="btn btn-sm btn-del" onclick="deletePet(${p.id}, '${esc(p.name)}')">删除</button>
            </td>
        </tr>
    `).join('');
}

async function openPetModal(id = null) {
    let pet = { name: '', categoryId: state.categories[0]?.id || '', breed: '', age: 1, gender: '公', status: '待领养', intakeDate: new Date().toISOString().slice(0, 10) };
    if (id) {
        const res = await callApi(api.get('/pets/' + id));
        if (!res) return;
        pet = res.data;
    }
    const catOpts = state.categories.map(c => `<option value="${c.id}" ${c.id === pet.categoryId ? 'selected' : ''}>${esc(c.name)}</option>`).join('');
    openModal(id ? '编辑宠物档案 #' + id : '新增宠物档案', `
        <div class="form-grid-2">
            <div class="form-row">
                <label>宠物名字 *</label>
                <input class="input" name="name" value="${esc(pet.name)}" required>
            </div>
            <div class="form-row">
                <label>所属品类 *</label>
                <select class="input" name="categoryId" required>${catOpts}</select>
            </div>
        </div>
        <div class="form-grid-2">
            <div class="form-row">
                <label>品种</label>
                <input class="input" name="breed" value="${esc(pet.breed)}">
            </div>
            <div class="form-row">
                <label>年龄（岁）</label>
                <input class="input" type="number" min="0" name="age" value="${pet.age ?? 1}">
            </div>
        </div>
        <div class="form-grid-2">
            <div class="form-row">
                <label>性别</label>
                <select class="input" name="gender">
                    <option value="公" ${pet.gender === '公' ? 'selected' : ''}>公</option>
                    <option value="母" ${pet.gender === '母' ? 'selected' : ''}>母</option>
                </select>
            </div>
            <div class="form-row">
                <label>状态</label>
                <select class="input" name="status">
                    <option value="待领养" ${pet.status === '待领养' ? 'selected' : ''}>待领养</option>
                    <option value="已领养" ${pet.status === '已领养' ? 'selected' : ''}>已领养</option>
                </select>
            </div>
        </div>
        <div class="form-row">
            <label>入园日期</label>
            <input class="input" type="date" name="intakeDate" value="${esc(pet.intakeDate || '')}">
        </div>
        <div class="modal-actions">
            <button type="button" class="btn btn-ghost" onclick="closeModal()">取消</button>
            <button type="submit" class="btn btn-primary">保存</button>
        </div>
    `, async (data) => {
        data.categoryId = Number(data.categoryId);
        data.age = data.age ? Number(data.age) : null;
        const res = id ? await callApi(api.put('/pets/' + id, data)) : await callApi(api.post('/pets', data));
        if (res) {
            showToast(res.message);
            closeModal();
            refreshCurrentTab();
        }
    });
}

async function deletePet(id, name) {
    if (!confirm(`确定要删除宠物「${name}」吗？（将同时清理其健康档案）`)) return;
    const res = await callApi(api.delete('/pets/' + id));
    if (res) {
        showToast(res.message);
        refreshCurrentTab();
    }
}

async function viewPetHealthQuick(petId) {
    const res = await callApi(api.get(`/pets/${petId}/with-health`));
    if (!res) return;
    const p = res.data;
    const h = p.health;
    openModal(`一对一关联详情：${p.name} 的健康档案`, `
        <div style="font-size:13px;line-height:1.8">
            <p><strong>宠物信息：</strong>#${p.id} ${esc(p.name)} · ${esc(p.breed)} · ${esc(p.gender)} · ${p.age}岁（${esc(p.status)}）</p>
            <hr style="border:none;border-top:1px dashed #e5ddd4;margin:10px 0">
            ${h ? `
                <p><strong>疫苗完成：</strong>${h.vaccineDone === 1 ? '✅ 已完成' : '⏳ 未完成'}</p>
                <p><strong>是否绝育：</strong>${h.sterilized === 1 ? '✅ 已绝育' : '❌ 未绝育'}</p>
                <p><strong>体检日期：</strong>${esc(h.checkDate || '-')}</p>
                <p><strong>健康备注：</strong>${esc(h.healthNote || '-')}</p>
            ` : '<div class="health-empty">该宠物尚未建立健康档案，可在「宠物健康档案」模块新增。</div>'}
        </div>
        <div class="modal-actions">
            <button type="button" class="btn btn-primary" onclick="closeModal()">关闭</button>
        </div>
    `, null);
}

/* ==================== 2. 品类管理 ==================== */
async function loadCategories() {
    const res = await callApi(api.get('/categories'));
    if (!res) return;
    const list = res.data || [];
    const tbody = document.getElementById('categoriesTableBody');
    tbody.innerHTML = list.map(c => `
        <tr>
            <td>#${c.id}</td>
            <td><strong>${esc(c.name)}</strong></td>
            <td>${esc(c.description)}</td>
            <td><span class="tag tag-orange">${c.petCount ?? 0} 只</span></td>
            <td class="ops-cell">
                <button class="btn btn-sm btn-edit" onclick="openCategoryModal(${c.id})">编辑</button>
                <button class="btn btn-sm btn-del" onclick="deleteCategory(${c.id}, '${esc(c.name)}')">删除</button>
            </td>
        </tr>
    `).join('');
}

async function openCategoryModal(id = null) {
    let cat = { name: '', description: '' };
    if (id) {
        const res = await callApi(api.get('/categories/' + id));
        if (!res) return;
        cat = res.data;
    }
    openModal(id ? '编辑宠物品类 #' + id : '新增宠物品类', `
        <div class="form-row">
            <label>品类名称 *</label>
            <input class="input" name="name" value="${esc(cat.name)}" required>
        </div>
        <div class="form-row">
            <label>品类描述</label>
            <textarea class="input" name="description" rows="3">${esc(cat.description)}</textarea>
        </div>
        <div class="modal-actions">
            <button type="button" class="btn btn-ghost" onclick="closeModal()">取消</button>
            <button type="submit" class="btn btn-primary">保存</button>
        </div>
    `, async (data) => {
        const res = id ? await callApi(api.put('/categories/' + id, data)) : await callApi(api.post('/categories', data));
        if (res) {
            showToast(res.message);
            closeModal();
            refreshCurrentTab();
        }
    });
}

async function deleteCategory(id, name) {
    if (!confirm(`确定要删除品类「${name}」吗？`)) return;
    const res = await callApi(api.delete('/categories/' + id));
    if (res) {
        showToast(res.message);
        refreshCurrentTab();
    }
}

/* ==================== 3. 领养人管理 ==================== */
async function loadAdopters() {
    const keyword = document.getElementById('adopterKeyword').value.trim();
    const res = await callApi(api.get('/adopters', { params: keyword ? { keyword } : {} }));
    if (!res) return;
    const list = res.data || [];
    const tbody = document.getElementById('adoptersTableBody');
    if (!list.length) {
        tbody.innerHTML = '<tr><td colspan="7" class="empty-cell">暂无匹配的领养人信息</td></tr>';
        return;
    }
    tbody.innerHTML = list.map(a => `
        <tr>
            <td>#${a.id}</td>
            <td><strong>${esc(a.name)}</strong></td>
            <td>${esc(a.gender)}</td>
            <td>${esc(a.phone)}</td>
            <td>${esc(a.address)}</td>
            <td><code>${esc(a.idCard)}</code></td>
            <td class="ops-cell">
                <button class="btn btn-sm btn-edit" onclick="openAdopterModal(${a.id})">编辑</button>
                <button class="btn btn-sm btn-del" onclick="deleteAdopter(${a.id}, '${esc(a.name)}')">删除</button>
            </td>
        </tr>
    `).join('');
}

async function openAdopterModal(id = null) {
    let a = { name: '', gender: '男', phone: '', address: '', idCard: '' };
    if (id) {
        const res = await callApi(api.get('/adopters/' + id));
        if (!res) return;
        a = res.data;
    }
    openModal(id ? '编辑领养人 #' + id : '新增领养人', `
        <div class="form-grid-2">
            <div class="form-row">
                <label>姓名 *</label>
                <input class="input" name="name" value="${esc(a.name)}" required>
            </div>
            <div class="form-row">
                <label>性别</label>
                <select class="input" name="gender">
                    <option value="男" ${a.gender === '男' ? 'selected' : ''}>男</option>
                    <option value="女" ${a.gender === '女' ? 'selected' : ''}>女</option>
                </select>
            </div>
        </div>
        <div class="form-grid-2">
            <div class="form-row">
                <label>联系电话</label>
                <input class="input" name="phone" value="${esc(a.phone)}">
            </div>
            <div class="form-row">
                <label>身份证号</label>
                <input class="input" name="idCard" value="${esc(a.idCard)}">
            </div>
        </div>
        <div class="form-row">
            <label>家庭住址</label>
            <input class="input" name="address" value="${esc(a.address)}">
        </div>
        <div class="modal-actions">
            <button type="button" class="btn btn-ghost" onclick="closeModal()">取消</button>
            <button type="submit" class="btn btn-primary">保存</button>
        </div>
    `, async (data) => {
        const res = id ? await callApi(api.put('/adopters/' + id, data)) : await callApi(api.post('/adopters', data));
        if (res) {
            showToast(res.message);
            closeModal();
            refreshCurrentTab();
        }
    });
}

async function deleteAdopter(id, name) {
    if (!confirm(`确定要删除领养人「${name}」吗？`)) return;
    const res = await callApi(api.delete('/adopters/' + id));
    if (res) {
        showToast(res.message);
        refreshCurrentTab();
    }
}

/* ==================== 4. 领养记录管理 ==================== */
async function loadRecords() {
    const res = await callApi(api.get('/records'));
    if (!res) return;
    const list = res.data || [];
    const tbody = document.getElementById('recordsTableBody');
    if (!list.length) {
        tbody.innerHTML = '<tr><td colspan="8" class="empty-cell">暂无领养记录</td></tr>';
        return;
    }
    tbody.innerHTML = list.map(r => `
        <tr>
            <td>#${r.id}</td>
            <td><strong>${esc(r.petName)}</strong> <span class="tag tag-gray">${esc(r.petBreed)}</span></td>
            <td>${esc(r.adopterName)}</td>
            <td>${esc(r.adopterPhone)}</td>
            <td>${esc(r.adoptDate || '-')}</td>
            <td>${esc(r.staffName)}</td>
            <td>${esc(r.remark)}</td>
            <td class="ops-cell">
                <button class="btn btn-sm btn-edit" onclick="openRecordModal(${r.id})">编辑</button>
                <button class="btn btn-sm btn-del" onclick="deleteRecord(${r.id})">删除</button>
            </td>
        </tr>
    `).join('');
}

async function openRecordModal(id = null) {
    let rec = { petId: state.pets[0]?.id || '', adopterId: state.adopters[0]?.id || '', adoptDate: new Date().toISOString().slice(0, 10), staffName: '陈老师', remark: '' };
    if (id) {
        const res = await callApi(api.get('/records/' + id));
        if (!res) return;
        rec = res.data;
    }
    const petOpts = state.pets.map(p => `<option value="${p.id}" ${p.id === rec.petId ? 'selected' : ''}>#${p.id} ${esc(p.name)}（${esc(p.status)}）</option>`).join('');
    const adpOpts = state.adopters.map(a => `<option value="${a.id}" ${a.id === rec.adopterId ? 'selected' : ''}>#${a.id} ${esc(a.name)}（${esc(a.phone)}）</option>`).join('');
    openModal(id ? '编辑领养记录 #' + id : '登记新领养记录（事务同步宠物状态）', `
        <div class="form-row">
            <label>领养宠物 *</label>
            <select class="input" name="petId" required>${petOpts}</select>
        </div>
        <div class="form-row">
            <label>领养人 *</label>
            <select class="input" name="adopterId" required>${adpOpts}</select>
        </div>
        <div class="form-grid-2">
            <div class="form-row">
                <label>领养日期</label>
                <input class="input" type="date" name="adoptDate" value="${esc(rec.adoptDate || '')}">
            </div>
            <div class="form-row">
                <label>经办人</label>
                <input class="input" name="staffName" value="${esc(rec.staffName)}">
            </div>
        </div>
        <div class="form-row">
            <label>备注说明</label>
            <textarea class="input" name="remark" rows="2">${esc(rec.remark)}</textarea>
        </div>
        <div class="modal-actions">
            <button type="button" class="btn btn-ghost" onclick="closeModal()">取消</button>
            <button type="submit" class="btn btn-primary">提交登记</button>
        </div>
    `, async (data) => {
        data.petId = Number(data.petId);
        data.adopterId = Number(data.adopterId);
        const res = id ? await callApi(api.put('/records/' + id, data)) : await callApi(api.post('/records', data));
        if (res) {
            showToast(res.message);
            closeModal();
            refreshCurrentTab();
        }
    });
}

async function deleteRecord(id) {
    if (!confirm(`确定删除领养记录 #${id} 吗？若对应宠物无其他领养记录，其状态将自动恢复为「待领养」。`)) return;
    const res = await callApi(api.delete('/records/' + id));
    if (res) {
        showToast(res.message);
        refreshCurrentTab();
    }
}

/* ==================== 5. 健康档案管理 ==================== */
async function loadHealthList() {
    const res = await callApi(api.get('/health'));
    if (!res) return;
    const list = res.data || [];
    state.healthList = list;
    const tbody = document.getElementById('healthTableBody');
    if (!list.length) {
        tbody.innerHTML = '<tr><td colspan="7" class="empty-cell">暂无健康档案记录</td></tr>';
        return;
    }
    tbody.innerHTML = list.map(h => `
        <tr>
            <td>#${h.petId}</td>
            <td><strong>${esc(h.petName || '未知')}</strong> <span class="tag tag-gray">${esc(h.petBreed || '')}</span></td>
            <td><span class="tag ${h.vaccineDone === 1 ? 'tag-green' : 'tag-warn'}">${h.vaccineDone === 1 ? '已完成' : '未完成'}</span></td>
            <td><span class="tag ${h.sterilized === 1 ? 'tag-teal' : 'tag-gray'}">${h.sterilized === 1 ? '已绝育' : '未绝育'}</span></td>
            <td>${esc(h.checkDate || '-')}</td>
            <td>${esc(h.healthNote)}</td>
            <td class="ops-cell">
                <button class="btn btn-sm btn-edit" onclick="openHealthModal(${h.petId})">编辑</button>
                <button class="btn btn-sm btn-del" onclick="deleteHealth(${h.petId})">删除</button>
            </td>
        </tr>
    `).join('');
}

async function openHealthModal(petId = null) {
    let h = { petId: '', vaccineDone: 1, sterilized: 0, checkDate: new Date().toISOString().slice(0, 10), healthNote: '' };
    if (petId) {
        const res = await callApi(api.get('/health/' + petId));
        if (!res) return;
        h = res.data;
    }
    const existingIds = new Set(state.healthList.map(x => x.petId));
    const availablePets = petId ? state.pets : state.pets.filter(p => !existingIds.has(p.id));
    if (!petId && !availablePets.length) {
        showToast('所有在册宠物均已有健康档案，请直接编辑对应档案', true);
        return;
    }
    const petOpts = availablePets.map(p => `<option value="${p.id}" ${p.id === h.petId ? 'selected' : ''}>#${p.id} ${esc(p.name)}（${esc(p.breed)}）</option>`).join('');
    openModal(petId ? '编辑宠物健康档案 #' + petId : '新建宠物健康档案', `
        <div class="form-row">
            <label>对应宠物 *</label>
            <select class="input" name="petId" ${petId ? 'disabled' : ''} required>${petOpts}</select>
        </div>
        <div class="form-grid-2">
            <div class="form-row">
                <label>是否完成疫苗</label>
                <select class="input" name="vaccineDone">
                    <option value="1" ${h.vaccineDone === 1 ? 'selected' : ''}>已完成</option>
                    <option value="0" ${h.vaccineDone === 0 ? 'selected' : ''}>未完成</option>
                </select>
            </div>
            <div class="form-row">
                <label>是否已绝育</label>
                <select class="input" name="sterilized">
                    <option value="1" ${h.sterilized === 1 ? 'selected' : ''}>已绝育</option>
                    <option value="0" ${h.sterilized === 0 ? 'selected' : ''}>未绝育</option>
                </select>
            </div>
        </div>
        <div class="form-row">
            <label>体检日期</label>
            <input class="input" type="date" name="checkDate" value="${esc(h.checkDate || '')}">
        </div>
        <div class="form-row">
            <label>健康备注</label>
            <textarea class="input" name="healthNote" rows="3">${esc(h.healthNote)}</textarea>
        </div>
        <div class="modal-actions">
            <button type="button" class="btn btn-ghost" onclick="closeModal()">取消</button>
            <button type="submit" class="btn btn-primary">保存</button>
        </div>
    `, async (data) => {
        data.petId = petId ? petId : Number(data.petId);
        data.vaccineDone = Number(data.vaccineDone);
        data.sterilized = Number(data.sterilized);
        const res = petId ? await callApi(api.put('/health/' + petId, data)) : await callApi(api.post('/health', data));
        if (res) {
            showToast(res.message);
            closeModal();
            refreshCurrentTab();
        }
    });
}

async function deleteHealth(petId) {
    if (!confirm(`确定删除宠物 #${petId} 的健康档案吗？`)) return;
    const res = await callApi(api.delete('/health/' + petId));
    if (res) {
        showToast(res.message);
        refreshCurrentTab();
    }
}

/* ==================== 6. 多表关联查询演示 ==================== */
async function loadOneToMany() {
    const cid = document.getElementById('relCategoryFilter').value;
    const res = cid
        ? await callApi(api.get(`/categories/${cid}/with-pets`))
        : await callApi(api.get('/categories/with-pets'));
    if (!res) return;
    const list = cid ? (res.data ? [res.data] : []) : (res.data || []);
    const box = document.getElementById('oneToManyContainer');
    box.innerHTML = list.map(cat => {
        const pets = (cat.pets || []).filter(p => p && p.id);
        return `
            <div class="rel-card">
                <div class="rel-card-head">
                    <span class="rel-card-title">#${cat.id} ${esc(cat.name)}</span>
                    <span class="tag tag-orange">含 ${pets.length} 只宠物</span>
                </div>
                <div class="rel-sub-desc">${esc(cat.description)}</div>
                <div class="child-list">
                    ${pets.length ? pets.map(p => `
                        <div class="child-item">
                            <div><strong>${esc(p.name)}</strong> · ${esc(p.breed)}（${esc(p.gender)} / ${p.age}岁）</div>
                            <span class="tag ${p.status === '已领养' ? 'tag-teal' : 'tag-warn'}">${esc(p.status)}</span>
                        </div>
                    `).join('') : '<div class="health-empty">该品类下暂无宠物</div>'}
                </div>
            </div>
        `;
    }).join('');
}

async function loadOneToOne() {
    const pid = document.getElementById('relPetFilter').value;
    const res = pid
        ? await callApi(api.get(`/pets/${pid}/with-health`))
        : await callApi(api.get('/pets/with-health'));
    if (!res) return;
    const list = pid ? (res.data ? [res.data] : []) : (res.data || []);
    const box = document.getElementById('oneToOneContainer');
    box.innerHTML = list.map(p => {
        const h = p.health;
        return `
            <div class="rel-card">
                <div class="rel-card-head">
                    <span class="rel-card-title">#${p.id} ${esc(p.name)} · ${esc(p.breed)}</span>
                    <span class="tag ${p.status === '已领养' ? 'tag-teal' : 'tag-warn'}">${esc(p.status)}</span>
                </div>
                <div class="rel-sub-desc">品类：${esc(p.categoryName)} · 性别：${esc(p.gender)} · 年龄：${p.age}岁 · 入园：${esc(p.intakeDate || '-')}</div>
                ${h && h.petId ? `
                    <div class="health-box">
                        <div style="display:flex;gap:8px;margin-bottom:6px;flex-wrap:wrap">
                            <span class="tag ${h.vaccineDone === 1 ? 'tag-green' : 'tag-warn'}">疫苗：${h.vaccineDone === 1 ? '已完成' : '未完成'}</span>
                            <span class="tag ${h.sterilized === 1 ? 'tag-teal' : 'tag-gray'}">绝育：${h.sterilized === 1 ? '已绝育' : '未绝育'}</span>
                            <span class="tag tag-gray">体检：${esc(h.checkDate || '-')}</span>
                        </div>
                        <div><strong>健康备注：</strong>${esc(h.healthNote)}</div>
                    </div>
                ` : '<div class="health-empty">尚未录入一对一健康档案</div>'}
            </div>
        `;
    }).join('');
}

async function loadManyToMany() {
    const aid = document.getElementById('relAdopterFilter').value;
    const res = aid
        ? await callApi(api.get(`/adopters/${aid}/with-pets`))
        : await callApi(api.get('/adopters/with-pets'));
    if (!res) return;
    const list = aid ? (res.data ? [res.data] : []) : (res.data || []);
    const box = document.getElementById('manyToManyContainer');
    box.innerHTML = list.map(a => {
        const pets = (a.pets || []).filter(p => p && p.id);
        return `
            <div class="rel-card">
                <div class="rel-card-head">
                    <span class="rel-card-title">#${a.id} ${esc(a.name)}（${esc(a.gender)}）</span>
                    <span class="tag tag-teal">领养 ${pets.length} 只宠物</span>
                </div>
                <div class="rel-sub-desc">电话：${esc(a.phone)} · 地址：${esc(a.address)}</div>
                <div class="child-list">
                    ${pets.length ? pets.map(p => `
                        <div class="child-item">
                            <div><strong>${esc(p.name)}</strong> · ${esc(p.breed)} <span class="tag tag-orange">${esc(p.categoryName || '')}</span></div>
                            <span class="tag tag-gray">入园 ${esc(p.intakeDate || '-')}</span>
                        </div>
                    `).join('') : '<div class="health-empty">暂未通过 adoption_record 领养宠物</div>'}
                </div>
            </div>
        `;
    }).join('');
}

/* ==================== 模态框基础设施 ==================== */
let modalSubmitHandler = null;

function openModal(title, html, onSubmit) {
    document.getElementById('modalTitle').textContent = title;
    const form = document.getElementById('modalForm');
    form.innerHTML = html;
    modalSubmitHandler = onSubmit;
    document.getElementById('modalBackdrop').classList.add('open');
}

function closeModal() {
    document.getElementById('modalBackdrop').classList.remove('open');
    modalSubmitHandler = null;
}

/* ==================== 事件绑定 ==================== */
document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('.nav-item').forEach(btn => {
        btn.addEventListener('click', () => switchTab(btn.dataset.tab));
    });
    document.querySelectorAll('.subtab-btn').forEach(btn => {
        btn.addEventListener('click', () => openRelationSubtab(btn.dataset.subtab));
    });
    document.getElementById('btnRefreshAll').addEventListener('click', () => {
        refreshCurrentTab();
        showToast('数据已刷新');
    });
    document.getElementById('btnSearchPets').addEventListener('click', loadPets);
    document.getElementById('btnResetPets').addEventListener('click', () => {
        document.getElementById('petSearchName').value = '';
        document.getElementById('petSearchCategory').value = '';
        document.getElementById('petSearchStatus').value = '';
        loadPets();
    });
    document.getElementById('btnSearchAdopters').addEventListener('click', loadAdopters);
    document.getElementById('btnResetAdopters').addEventListener('click', () => {
        document.getElementById('adopterKeyword').value = '';
        loadAdopters();
    });
    document.getElementById('modalForm').addEventListener('submit', (e) => {
        e.preventDefault();
        if (!modalSubmitHandler) return;
        const fd = new FormData(e.target);
        const obj = {};
        fd.forEach((v, k) => { obj[k] = v; });
        modalSubmitHandler(obj);
    });
    document.getElementById('modalBackdrop').addEventListener('click', (e) => {
        if (e.target.id === 'modalBackdrop') closeModal();
    });

    switchTab('overview');
});
