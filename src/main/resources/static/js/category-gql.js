const CategoryGql = (() => {
    let modalObj;
    let currentPage = 0;

    function fetchPage(page = 0) {
        currentPage = page;
        const keyword = $('#searchInput').val().trim();
        const size = parseInt($('#sizeSelect').val(), 10) || 5;

        const query = `
            query ($keyword: String, $page: Int, $size: Int) {
                pagedCategories(keyword: $keyword, page: $page, size: $size) {
                    items {
                        id
                        name
                        iconPath
                        productCount
                    }
                    totalItems
                    totalPages
                    pageNumber
                    pageSize
                }
            }
        `;

        GqlClient.execute(query, { keyword, page, size })
            .then(data => {
                const pg = data.pagedCategories;
                renderTable(pg.items || []);
                renderPager(pg);
            })
            .catch(err => GqlClient.toast('Lỗi tải danh mục: ' + err, true));
    }

    function renderTable(items) {
        const tbody = $('#catRows');
        tbody.empty();
        if (items.length === 0) {
            tbody.append('<tr><td colspan="5" class="text-center py-4 text-muted">Không có danh mục nào phù hợp.</td></tr>');
            return;
        }
        items.forEach(c => {
            const tr = $('<tr>');
            tr.append(`<td><span class="badge text-bg-dark">#${c.id}</span></td>`);
            tr.append(`<td><img src="${GqlClient.esc(GqlClient.mediaUrl(c.iconPath))}" class="thumb-sm" onerror="this.src='https://via.placeholder.com/48?text=Cat'"></td>`);
            tr.append(`<td class="fw-semibold">${GqlClient.esc(c.name)}</td>`);
            tr.append(`<td class="text-center"><span class="badge rounded-pill text-bg-light border">${c.productCount} SP</span></td>`);

            const tdAct = $('<td class="text-end">');
            const btnEdit = $('<button class="btn btn-sm btn-outline-primary me-1"><i class="bi bi-pencil"></i> Sửa</button>');
            btnEdit.on('click', () => openEdit(c));
            const btnDel = $('<button class="btn btn-sm btn-outline-danger"><i class="bi bi-trash"></i> Xóa</button>');
            btnDel.on('click', () => remove(c.id, c.name));
            tdAct.append(btnEdit, btnDel);
            tr.append(tdAct);
            tbody.append(tr);
        });
    }

    function renderPager(pg) {
        const total = pg.totalPages || 0;
        const curr = pg.pageNumber || 0;
        $('#pagerSummary').text(`Trang ${total === 0 ? 0 : curr + 1}/${total} — Tổng ${pg.totalItems} danh mục`);

        const nav = $('#pagerButtons');
        nav.empty();
        if (total <= 1) return;

        const addBtn = (label, targetPage, disabled, active) => {
            const li = $(`<li class="page-item ${disabled ? 'disabled' : ''} ${active ? 'active' : ''}">
                <a class="page-link" href="#">${label}</a></li>`);
            if (!disabled) {
                li.find('a').on('click', e => {
                    e.preventDefault();
                    fetchPage(targetPage);
                });
            }
            nav.append(li);
        };

        addBtn('&laquo;', curr - 1, curr === 0, false);
        for (let i = 0; i < total; i++) {
            addBtn(String(i + 1), i, false, i === curr);
        }
        addBtn('&raquo;', curr + 1, curr >= total - 1, false);
    }

    function openCreate() {
        $('#catForm')[0].reset();
        $('#catId').val('');
        $('#catModalTitle').text('Thêm Danh Mục Mới');
        modalObj.show();
    }

    function openEdit(c) {
        $('#catForm')[0].reset();
        $('#catId').val(c.id);
        $('#catName').val(c.name);
        $('#catIconUrl').val(c.iconPath || '');
        $('#catModalTitle').text(`Cập Nhật Danh Mục #${c.id}`);
        modalObj.show();
    }

    async function handleSave(e) {
        e.preventDefault();
        try {
            const id = $('#catId').val();
            let iconPath = $('#catIconUrl').val().trim();
            const uploaded = await GqlClient.uploadMedia(document.getElementById('catIconFile'));
            if (uploaded) iconPath = uploaded;

            const input = { name: $('#catName').val().trim(), iconPath };
            if (!id) {
                await GqlClient.execute(
                    `mutation ($input: SaveCategoryInput!) { addCategory(input: $input) { id } }`,
                    { input }
                );
                GqlClient.toast('Đã thêm danh mục mới!');
            } else {
                await GqlClient.execute(
                    `mutation ($id: ID!, $input: SaveCategoryInput!) { editCategory(id: $id, input: $input) { id } }`,
                    { id, input }
                );
                GqlClient.toast('Đã cập nhật danh mục!');
            }
            modalObj.hide();
            fetchPage(currentPage);
        } catch (err) {
            GqlClient.toast('Lỗi: ' + err, true);
        }
    }

    function remove(id, name) {
        if (!confirm(`Xác nhận xóa danh mục "${name}"?`)) return;
        GqlClient.execute(`mutation ($id: ID!) { removeCategory(id: $id) }`, { id })
            .then(() => {
                GqlClient.toast('Đã xóa danh mục!');
                fetchPage(0);
            })
            .catch(err => GqlClient.toast('Xóa thất bại: ' + err, true));
    }

    function init() {
        modalObj = new bootstrap.Modal(document.getElementById('catModal'));
        $('#btnAddCat').on('click', openCreate);
        $('#catForm').on('submit', handleSave);
        $('#searchForm').on('submit', e => { e.preventDefault(); fetchPage(0); });
        $('#sizeSelect').on('change', () => fetchPage(0));
        $('#btnReset').on('click', () => { $('#searchInput').val(''); fetchPage(0); });
        fetchPage(0);
    }

    return { init };
})();

$(document).ready(() => CategoryGql.init());
