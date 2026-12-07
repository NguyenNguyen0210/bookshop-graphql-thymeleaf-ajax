const StoreHome = (() => {
    function renderCards(products) {
        const container = $('#catalogGrid');
        container.empty();
        $('#resultCounter').text(`${products.length} sản phẩm`);

        if (!products || products.length === 0) {
            container.html('<div class="col-12"><div class="alert alert-light border text-center py-4">Danh mục này hiện chưa có sản phẩm nào.</div></div>');
            return;
        }

        products.forEach(p => {
            const catTitle = p.category ? p.category.name : 'Khác';
            const discountTag = p.discount > 0
                ? `<span class="badge text-bg-danger position-absolute top-0 end-0 m-2">-${p.discount}%</span>`
                : '';

            const card = `
                <div class="col-sm-6 col-xl-4">
                    <div class="card store-card h-100 bg-white">
                        <div class="position-relative">
                            <img src="${GqlClient.esc(GqlClient.mediaUrl(p.imagePath))}" class="card-img-top" alt="${GqlClient.esc(p.name)}"
                                 onerror="this.src='https://via.placeholder.com/300x180?text=BookShop'">
                            ${discountTag}
                        </div>
                        <div class="card-body d-flex flex-column">
                            <span class="badge bg-success-subtle text-success-emphasis align-self-start mb-2">${GqlClient.esc(catTitle)}</span>
                            <h6 class="fw-bold mb-1">${GqlClient.esc(p.name)}</h6>
                            <p class="small text-muted flex-grow-1 mb-3">${GqlClient.esc(p.description || '')}</p>
                            <div class="d-flex justify-content-between align-items-center border-top pt-2">
                                <span class="fs-6 fw-bold text-danger">${GqlClient.vnd(p.price)}</span>
                                <small class="text-secondary"><i class="bi bi-box-seam me-1"></i>Còn ${p.quantity}</small>
                            </div>
                        </div>
                    </div>
                </div>
            `;
            container.append(card);
        });
    }

    function loadSidebarCategories() {
        const query = `
            query {
                allCategories {
                    id
                    name
                    productCount
                }
            }
        `;
        GqlClient.execute(query).then(data => {
            const listEl = $('#sidebarCategoryList');
            listEl.find('.cat-item-dynamic').remove();
            (data.allCategories || []).forEach(c => {
                const li = $(`
                    <button type="button" class="list-group-item list-group-item-action d-flex justify-content-between align-items-center cat-item-dynamic">
                        <span><i class="bi bi-bookmark-fill me-2"></i>${GqlClient.esc(c.name)}</span>
                        <span class="badge rounded-pill text-bg-light text-dark">${c.productCount}</span>
                    </button>
                `);
                li.on('click', () => loadByCategory(c.id, c.name, li));
                listEl.append(li);
            });
        });
    }

    function loadAllSortedByPriceAsc() {
        $('#sidebarCategoryList .list-group-item').removeClass('active');
        $('#btnAllSorted').addClass('active');
        $('#catalogHeading').text('Tất Cả Sản Phẩm (Giá Từ Thấp Đến Cao)');
        $('#gqlQueryTag').text('allProductsSortedByPriceAsc');

        const query = `
            query {
                allProductsSortedByPriceAsc {
                    id
                    name
                    price
                    quantity
                    discount
                    imagePath
                    description
                    category {
                        id
                        name
                    }
                }
            }
        `;
        GqlClient.execute(query)
            .then(data => renderCards(data.allProductsSortedByPriceAsc || []))
            .catch(err => $('#catalogGrid').html(`<div class="col-12"><div class="alert alert-danger">${GqlClient.esc(err)}</div></div>`));
    }

    function loadByCategory(categoryId, categoryName, clickedEl) {
        $('#sidebarCategoryList .list-group-item').removeClass('active');
        if (clickedEl) clickedEl.addClass('active');
        $('#catalogHeading').text(`Danh Mục: ${categoryName}`);
        $('#gqlQueryTag').text(`findProductsByCategory(categoryId: ${categoryId})`);

        const query = `
            query ($categoryId: ID!) {
                findProductsByCategory(categoryId: $categoryId) {
                    id
                    name
                    price
                    quantity
                    discount
                    imagePath
                    description
                    category {
                        id
                        name
                    }
                }
            }
        `;
        GqlClient.execute(query, { categoryId })
            .then(data => renderCards(data.findProductsByCategory || []))
            .catch(err => $('#catalogGrid').html(`<div class="col-12"><div class="alert alert-danger">${GqlClient.esc(err)}</div></div>`));
    }

    function init() {
        $('#btnAllSorted').on('click', loadAllSortedByPriceAsc);
        loadSidebarCategories();
        loadAllSortedByPriceAsc();
    }

    return { init };
})();

$(document).ready(() => StoreHome.init());
