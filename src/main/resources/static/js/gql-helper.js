const GqlClient = (() => {
    function execute(query, variables = {}) {
        return new Promise((resolve, reject) => {
            $.ajax({
                url: '/graphql',
                method: 'POST',
                contentType: 'application/json; charset=utf-8',
                dataType: 'json',
                data: JSON.stringify({ query, variables }),
                success: (resp) => {
                    if (resp.errors && resp.errors.length > 0) {
                        reject(resp.errors[0].message || 'GraphQL Error');
                    } else {
                        resolve(resp.data);
                    }
                },
                error: (xhr) => reject(xhr.responseText || 'Không kết nối được GraphQL endpoint')
            });
        });
    }

    function uploadMedia(fileInputEl) {
        return new Promise((resolve, reject) => {
            if (!fileInputEl || !fileInputEl.files || fileInputEl.files.length === 0) {
                resolve(null);
                return;
            }
            const fd = new FormData();
            fd.append('file', fileInputEl.files[0]);
            $.ajax({
                url: '/api/media/upload',
                method: 'POST',
                data: fd,
                processData: false,
                contentType: false,
                success: (res) => resolve(res.url),
                error: () => reject('Tải ảnh lên thất bại!')
            });
        });
    }

    function mediaUrl(path) {
        if (!path) return 'https://via.placeholder.com/300x180?text=No+Image';
        if (path.startsWith('http://') || path.startsWith('https://') || path.startsWith('/')) {
            return path;
        }
        return '/media/' + path;
    }

    function vnd(num) {
        return Number(num || 0).toLocaleString('vi-VN') + ' đ';
    }

    function esc(text) {
        return $('<div>').text(text ?? '').html();
    }

    function toast(msg, isError = false) {
        const el = document.getElementById('appToast');
        if (!el) return;
        $('#appToastBody').text(msg);
        el.className = 'toast align-items-center text-white border-0 ' + (isError ? 'bg-danger' : 'bg-success');
        bootstrap.Toast.getOrCreateInstance(el, { delay: 3000 }).show();
    }

    return { execute, uploadMedia, mediaUrl, vnd, esc, toast };
})();
