const ProductGql = (() => {
    let modalObj;
    let currentPage = 0;

    function loadCategories() {
        return GqlClient.execute(`query { allCategories { id name } }`).then(data => {
            const cats = data.allCategories || [];
            const opts = cats.map(c => `<option value="${c.id}">${GqlClient.esc(c.name)}</option>`).join('');
            $('#prodCategoryId').html(opts);
            const curr = $('#filterCategory').val();
            $('#filterCategory').html('<option value="">Tất cả danh mục</option>' + opts).val(curr);
        });
    }

    function fetchPage(page = 0) {
        currentPage = page;
        const keyword = $('#searchInput').val().trim();
        const catVal = $('#filterCategory').val();
        const categoryId = catVal ? catVal : null;
        const priceOrder = $('#sortSelect').val() || null;
        const size = parseInt($('#sizeSelect').val(), 10) || 5;

        const query = `
            query ($keyword: String, $categoryId: ID, $priceOrder: String, $page: Int, $size: Int) {
                pagedProducts(keyword: $keyword, categoryId: $categoryId, priceOrder: $priceOrder, page: $page, size: $size) {
                    items {
                        id
                        name
                        price
                        quantity
                        discount
                        imagePath
                        description
                        active
                        category {
                            id
                            name
                        }
                    }
                    totalItems
                    totalPages
                    pageNumber
                    pageSize
                }
            }
        `;

        GqlClient.execute(query, { keyword, categoryId, priceOrder, page, size })
            .then(data => {
                const pg = data.pagedProducts;
                renderTable(pg.items || []);
                renderPager(pg);
            })
            .catch(err => GqlClient.toast('Lỗi tải sản phẩm: ' + err, true));
    }

    function renderTable(items) {
        const tbody = $('#prodRows');
        tbody.empty();
        if (items.length === 0) {
            tbody.append('<tr><td colspan="8" class="text-center py-4 text-muted">Không có sản phẩm nào phù hợp.</td></tr>');
            return;
        }
        items.forEach(p => {
            const tr = $('<tr>');
            tr.append(`<td><span class="badge text-bg-dark">#${p.id}</span></td>`);
            tr.append(`<td><img src="${GqlClient.esc(GqlClient.mediaUrl(p.imagePath))}" class="thumb-sm" onerror="this.src='https://via.placeholder.com/48?text=SP'"></td>`);
            tr.append(`<td><div class="fw-semibold">${GqlClient.esc(p.name)}</div><small class="text-muted">${GqlClient.esc(p.description || '')}</small></td>`);
            tr.append(`<td><span class="badge bg-success-subtle text-success-emphasis">${GqlClient.esc(p.category ? p.category.name : '—')}</span></td>`);
            tr.append(`<td class="text-end fw-bold text-danger">${GqlClient.vnd(p.price)}</td>`);
            tr.append(`<td class="text-center">${p.quantity} <small class="text-muted">(-${p.discount}%)</small></td>`);
            tr.append(`<td class="text-center">${p.active
                ? '<span class="badge text-bg-success">Đang bán</span>'
                : '<span class="badge text-bg-secondary">Tạm ẩn</span>'}</td>`);

            const tdAct = $('<td class="text-end">');
            const btnEdit = $('<button class="btn btn-sm btn-outline-primary me-1"><i class="bi bi-pencil"></i> Sửa</button>');
            btnEdit.on('click', () => openEdit(p));
            const btnDel = $('<button class="btn btn-sm btn-outline-danger"><i class="bi bi-trash"></i> Xóa</button>');
            btnDel.on('click', () => remove(p.id, p.name));
            tdAct.append(btnEdit, btnDel);
            tr.append(tdAct);
            tbody.append(tr);
        });
    }

    function renderPager(pg) {
        const total = pg.totalPages || 0;
        const curr = pg.pageNumber || 0;
        $('#pagerSummary').text(`Trang ${total === 0 ? 0 : curr + 1}/${total} — Tổng ${pg.totalItems} sản phẩm`);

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
        $('#prodForm')[0].reset();
        $('#prodId').val('');
        $('#prodActive').val('true');
        $('#prodModalTitle').text('Thêm Sản Phẩm Mới');
        loadCategories().then(() => modalObj.show());
    }

    function openEdit(p) {
        $('#prodForm')[0].reset();
        loadCategories().then(() => {
            $('#prodId').val(p.id);
            $('#prodName').val(p.name);
            $('#prodPrice').val(p.price);
            $('#prodQuantity').val(p.quantity);
            $('#prodDiscount').val(p.discount);
            $('#prodImageUrl').val(p.imagePath || '');
            $('#prodActive').val(String(p.active));
            $('#prodDescription').val(p.description || '');
            if (p.category) $('#prodCategoryId').val(p.category.id);
            $('#prodModalTitle').text(`Cập Nhật Sản Phẩm #${p.id}`);
            modalObj.show();
        });
    }

    async function handleSave(e) {
        e.preventDefault();
        try {
            const id = $('#prodId').val();
            let imagePath = $('#prodImageUrl').val().trim();
            const uploaded = await GqlClient.uploadMedia(document.getElementById('prodImageFile'));
            if (uploaded) imagePath = uploaded;

            const input = {
                name: $('#prodName').val().trim(),
                price: parseFloat($('#prodPrice').val()),
                quantity: parseInt($('#prodQuantity').val(), 10),
                discount: parseFloat($('#prodDiscount').val() || '0'),
                imagePath,
                description: $('#prodDescription').val().trim(),
                active: $('#prodActive').val() === 'true',
                categoryId: $('#prodCategoryId').val()
            };

            if (!id) {
                await GqlClient.execute(
                    `mutation ($input: SaveProductInput!) { addProduct(input: $input) { id } }`,
                    { input }
                );
                GqlClient.toast('Đã thêm sản phẩm mới!');
            } else {
                await GqlClient.execute(
                    `mutation ($id: ID!, $input: SaveProductInput!) { editProduct(id: $id, input: $input) { id } }`,
                    { id, input }
                );
                GqlClient.toast('Đã cập nhật sản phẩm!');
            }
            modalObj.hide();
            fetchPage(currentPage);
        } catch (err) {
            GqlClient.toast('Lỗi: ' + err, true);
        }
    }

    function remove(id, name) {
        if (!confirm(`Xác nhận xóa sản phẩm "${name}"?`)) return;
        GqlClient.execute(`mutation ($id: ID!) { removeProduct(id: $id) }`, { id })
            .then(() => {
                GqlClient.toast('Đã xóa sản phẩm!');
                fetchPage(0);
            })
            .catch(err => GqlClient.toast('Xóa thất bại: ' + err, true));
    }

    function init() {
        modalObj = new bootstrap.Modal(document.getElementById('prodModal'));
        $('#btnAddProd').on('click', openCreate);
        $('#prodForm').on('submit', handleSave);
        $('#searchForm').on('submit', e => { e.preventDefault(); fetchPage(0); });
        $('#filterCategory, #sortSelect, #sizeSelect').on('change', () => fetchPage(0));
        $('#btnReset').on('click', () => {
            $('#searchInput').val('');
            $('#filterCategory').val('');
            $('#sortSelect').val('');
            fetchPage(0);
        });
        loadCategories().then(() => fetchPage(0));
    }

    return { init };
})();

$(document).ready(() => ProductGql.init());
