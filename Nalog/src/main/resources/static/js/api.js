'use strict';

const api = (() => {
    let csrf = null;
    function ajax(options, allowUnauthorized = false) {
        return new Promise((resolve, reject) => {
            $.ajax({dataType: 'json', ...options})
                .done(data => resolve(data ?? null))
                .fail((xhr, textStatus) => {
                    if (xhr.status === 401 && !allowUnauthorized) location.replace('/login.html');
                    if (xhr.status === 403) csrf = null;
                    const message = xhr.responseJSON?.message || (textStatus === 'parsererror'
                        ? 'Сервер вернул неверный формат данных.'
                        : xhr.status ? 'Ошибка запроса (' + xhr.status + ')' : 'Не удалось подключиться к серверу.');
                    reject(new Error(message));
                });
        });
    }
    async function token() {
        csrf = await ajax({url: '/api/auth/csrf', method: 'GET'}, true);
        if (!csrf?.token || !csrf.headerName) throw new Error('Неверный формат CSRF-токена.');
        return csrf;
    }
    async function request(url, options = {}) {
        const method = options.method || 'GET';
        const headers = {};
        if (!['GET', 'HEAD', 'OPTIONS'].includes(method)) {
            const value = csrf || await token();
            headers[value.headerName] = value.token;
        }
        const settings = {url, method, headers};
        if (options.body !== undefined) {
            settings.data = options.form ? options.body : JSON.stringify(options.body);
            settings.contentType = options.form ? 'application/x-www-form-urlencoded; charset=UTF-8' : 'application/json; charset=UTF-8';
            settings.processData = false;
        }
        return ajax(settings, options.allowUnauthorized);
    }
    return {request, token, resetToken() { csrf = null; }};
})();