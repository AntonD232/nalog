'use strict';

$('#login-form').on('submit', async function (event) {
    event.preventDefault();
    const form = $(this), button = form.find('button[type=submit]');
    button.prop('disabled', true);
    $('#status').prop('hidden', true);
    try {
        await api.request('/api/auth/login', {
            method: 'POST', body: form.serialize(), form: true, allowUnauthorized: true
        });
        api.resetToken();
        location.replace('/dashboard.html');
    } catch (error) {
        $('#status').text(error.message || 'Не удалось войти в систему.').prop('hidden', false);
    } finally {
        button.prop('disabled', false);
    }
});